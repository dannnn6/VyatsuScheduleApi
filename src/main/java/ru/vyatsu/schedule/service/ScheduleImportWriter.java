package ru.vyatsu.schedule.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.dto.GroupImportResult;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.model.*;
import ru.vyatsu.schedule.parser.*;
import ru.vyatsu.schedule.repository.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class ScheduleImportWriter {

    private final StudyGroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final LessonRepository lessonRepository;
    private final LessonDetailsRepository detailsRepository;

    public ScheduleImportWriter(
        StudyGroupRepository groupRepository, TeacherRepository teacherRepository,
        LessonRepository lessonRepository, LessonDetailsRepository detailsRepository
    ) {
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
        this.lessonRepository = lessonRepository;
        this.detailsRepository = detailsRepository;
    }

    private record GroupChange(StudyGroup group, boolean created, boolean updated) {}
    private record TeacherChange(Teacher teacher, boolean created) {}

    // Сравниваем занятия по значимым данным, а не по ID строки в PostgreSQL.
    private record LessonKey(
        LocalDate date, LocalTime start, LocalTime end, String title, String type,
        String surname, String initials, String room, String subgroup
    ) {}

    @Transactional
    public GroupImportResult saveGroups(GroupCatalog catalog) {
        if (catalog.groups().isEmpty() || !catalog.issues().isEmpty()) {
            throw rejected("Каталог пуст или содержит ошибки. БД не изменена");
        }

        int created = 0;
        int updated = 0;
        for (CatalogGroup item : catalog.groups()) {
            GroupChange change = saveGroup(item.externalId(), item.name());
            if (change.created()) {
                created++;
            } else if (change.updated()) {
                updated++;
            }
        }

        int total = catalog.groups().size();
        return new GroupImportResult(total, created, updated, total - created - updated);
    }

    @Transactional
    public ScheduleImportResult saveSchedule(ParsedSchedule schedule, boolean replaceMissing) {
        validateSchedule(schedule);

        Map<LessonKey, ParsedLesson> incoming = new LinkedHashMap<>();
        for (ParsedLesson parsed : schedule.lessons()) {
            incoming.putIfAbsent(keyOf(parsed), parsed);
        }

        GroupChange groupChange = saveGroup(schedule.externalId(), schedule.groupName());
        StudyGroup group = groupChange.group();
        LocalDate start = schedule.period().start();
        LocalDate end = schedule.period().end();

        List<Lesson> previous = lessonRepository
            .findDistinctByGroups_IdAndLessonDateBetweenOrderByLessonDateAscStartTimeAsc(
                group.getId(), start, end
            );

        Map<LessonKey, Lesson> matching = findMatching(previous, incoming.keySet());
        Set<Long> retained = new HashSet<>();
        for (Lesson lesson : matching.values()) {
            retained.add(lesson.getId());
        }

        // Удаляем только ранее импортированные занятия, исчезнувшие из нового PDF.
        // У одной пары могут быть другие группы, поэтому удаление строки — не всегда верно.
        List<Lesson> missing = previous.stream()
            .filter(Lesson::isImported)
            .filter(lesson -> !retained.contains(lesson.getId()))
            .toList();

        if (!missing.isEmpty() && !replaceMissing) {
            throw ApiChecks.conflict("Из расписания исчезло занятий: " + missing.size()
                + ". Проверьте PDF и при необходимости укажите replaceMissing=true");
        }

        int teachersCreated = 0;
        int lessonsCreated = 0;
        int unchanged = 0;
        int manualMatches = 0;
        int linked = 0;
        Map<LocalDate, List<Lesson>> candidatesByDate = new HashMap<>();

        for (var entry : incoming.entrySet()) {
            LessonKey key = entry.getKey();
            ParsedLesson parsed = entry.getValue();
            Lesson existing = matching.get(key);

            if (existing != null) {
                if (existing.isImported()) {
                    unchanged++;
                } else {
                    manualMatches++;
                }
            } else {
                Lesson shared = findSharedLesson(key, group, candidatesByDate);
                if (shared != null) {
                    shared.addGroup(group);
                    linked++;
                } else {
                    TeacherChange teacher = saveTeacher(parsed.teacherSurname(), parsed.teacherInitials());
                    if (teacher.created()) {
                        teachersCreated++;
                    }
                    createLesson(parsed, teacher.teacher(), group);
                    lessonsCreated++;
                }
            }
        }

        int deleted = 0;
        int unlinked = 0;
        for (Lesson old : missing) {
            old.removeGroup(group);
            unlinked++;
            if (old.getGroups().isEmpty()) {
                // LessonDetails удаляется каскадно на основании связи из этапа 1.
                lessonRepository.delete(old);
                deleted++;
            }
        }

        return new ScheduleImportResult(
            group.getId(), group.getExternalId(), group.getName(), start, end,
            schedule.period().semester(), groupChange.created(), groupChange.updated(),
            schedule.lessonsCount(), schedule.lessonsCount() - incoming.size(),
            teachersCreated, lessonsCreated, unchanged, manualMatches, linked, unlinked, deleted
        );
    }

    private GroupChange saveGroup(String externalId, String name) {
        if (externalId == null || !externalId.matches("[0-9]{1,20}") || !validText(name, 100)) {
            throw rejected("Некорректная группа в каталоге");
        }
        String cleanName = name.strip();
        Optional<StudyGroup> found = groupRepository.findByExternalId(externalId);

        if (found.isPresent()) {
            StudyGroup group = found.get();
            boolean updated = !Objects.equals(group.getName(), cleanName);
            if (updated) {
                group.setName(cleanName);
            }
            return new GroupChange(group, false, updated);
        }

        // Не присваиваем внешний ID пользовательской группе молча.
        if (groupRepository.findByNameIgnoreCase(cleanName).stream()
            .anyMatch(group -> group.getExternalId() == null)) {
            throw ApiChecks.conflict("Группа уже заведена вручную без externalId: " + cleanName
                + ". Укажите её внешний ID через PUT /api/groups/{id}");
        }

        StudyGroup group = new StudyGroup();
        group.setExternalId(externalId);
        group.setName(cleanName);
        return new GroupChange(groupRepository.save(group), true, false);
    }

    private TeacherChange saveTeacher(String surname, String initials) {
        String cleanInitials = initialsKey(initials);
        List<Teacher> matches = teacherRepository.findBySurnameIgnoreCase(surname.strip()).stream()
            .filter(teacher -> Objects.equals(initialsKey(teacher.getInitials()), cleanInitials))
            .toList();

        if (matches.size() > 1) {
            throw ApiChecks.conflict("Найдено несколько преподавателей с одинаковыми ФИО: "
                + surname + " " + initials);
        }
        if (matches.size() == 1) {
            return new TeacherChange(matches.getFirst(), false);
        }

        Teacher teacher = new Teacher();
        teacher.setSurname(surname.strip());
        teacher.setInitials(cleanInitials);
        return new TeacherChange(teacherRepository.save(teacher), true);
    }

    private Map<LessonKey, Lesson> findMatching(List<Lesson> previous, Set<LessonKey> incoming) {
        Map<LessonKey, Lesson> result = new HashMap<>();
        for (Lesson lesson : previous) {
            LessonKey key = keyOf(lesson);
            if (incoming.contains(key)) {
                Lesson oldMatch = result.get(key);
                // Если есть ручная и импортированная копии, оставляем ручную.
                if (oldMatch == null || (oldMatch.isImported() && !lesson.isImported())) {
                    result.put(key, lesson);
                }
            }
        }
        return result;
    }

    private Lesson findSharedLesson(
        LessonKey key, StudyGroup group, Map<LocalDate, List<Lesson>> candidatesByDate
    ) {
        // Подгруппы относятся к конкретной учебной группе — их не объединяем.
        // Для общей пары без аудитории или преподавателя совпадение ненадёжно.
        if (key.subgroup() != null || key.room() == null || key.surname() == null
            || key.initials() == null) {
            return null;
        }

        List<Lesson> candidates = candidatesByDate.computeIfAbsent(
            key.date(), lessonRepository::findByLessonDate
        );
        List<Lesson> matches = candidates.stream()
            .filter(Lesson::isImported)
            .filter(lesson -> !lesson.getGroups().isEmpty())
            .filter(lesson -> lesson.getGroups().stream()
                .noneMatch(g -> Objects.equals(g.getId(), group.getId())))
            .filter(lesson -> key.equals(keyOf(lesson)))
            .toList();

        if (matches.size() > 1) {
            throw ApiChecks.conflict("Найдено несколько совпадающих общих занятий: " + key.title());
        }
        return matches.isEmpty() ? null : matches.getFirst();
    }

    private void createLesson(ParsedLesson parsed, Teacher teacher, StudyGroup group) {
        Lesson lesson = new Lesson();
        lesson.setTitle(parsed.title().strip());
        lesson.setLessonType(parsed.lessonType().strip());
        lesson.setLessonDate(parsed.lessonDate());
        lesson.setStartTime(parsed.startTime());
        lesson.setEndTime(parsed.endTime());
        lesson.setTeacher(teacher);
        lesson.setImported(true);
        lesson = lessonRepository.save(lesson);
        lesson.addGroup(group);

        LessonDetails details = new LessonDetails();
        details.setRoom(ApiChecks.optionalText(parsed.room()));
        details.setSubgroup(ApiChecks.optionalText(parsed.subgroup()));
        lesson.setDetails(details);
        detailsRepository.save(details);
    }

    private LessonKey keyOf(ParsedLesson parsed) {
        return new LessonKey(
            parsed.lessonDate(), parsed.startTime(), parsed.endTime(), textKey(parsed.title()),
            textKey(parsed.lessonType()), textKey(parsed.teacherSurname()),
            initialsKey(parsed.teacherInitials()), roomKey(parsed.room()), textKey(parsed.subgroup())
        );
    }

    private LessonKey keyOf(Lesson lesson) {
        Teacher teacher = lesson.getTeacher();
        LessonDetails details = lesson.getDetails();
        return new LessonKey(
            lesson.getLessonDate(), lesson.getStartTime(), lesson.getEndTime(), textKey(lesson.getTitle()),
            textKey(lesson.getLessonType()), teacher == null ? null : textKey(teacher.getSurname()),
            teacher == null ? null : initialsKey(teacher.getInitials()),
            details == null ? null : roomKey(details.getRoom()),
            details == null ? null : textKey(details.getSubgroup())
        );
    }

    private String textKey(String value) {
        String text = ApiChecks.optionalText(value);
        return text == null ? null : text.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private String initialsKey(String value) {
        String text = ApiChecks.optionalText(value);
        return text == null ? null : text.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private String roomKey(String value) {
        String text = textKey(value);
        return text == null ? null : text.replaceAll("\\s*-\\s*", "-");
    }

    private void validateSchedule(ParsedSchedule schedule) {
        if (schedule.lessons().isEmpty() || !schedule.issues().isEmpty()
            || schedule.lessonsCount() != schedule.lessons().size()) {
            throw rejected("Расписание пусто или содержит предупреждения. БД не изменена");
        }

        for (ParsedLesson lesson : schedule.lessons()) {
            if (!Objects.equals(textKey(lesson.groupName()), textKey(schedule.groupName()))
                || lesson.lessonDate() == null || lesson.lessonDate().isBefore(schedule.period().start())
                || lesson.lessonDate().isAfter(schedule.period().end())
                || lesson.startTime() == null || lesson.endTime() == null
                || !lesson.endTime().isAfter(lesson.startTime())
                || !validText(lesson.title(), 300) || !validText(lesson.lessonType(), 50)
                || !validText(lesson.teacherSurname(), 100) || !validText(lesson.teacherInitials(), 10)
                || !validOptionalText(lesson.room(), 50) || !validOptionalText(lesson.subgroup(), 10)) {
                throw rejected("Некорректные данные занятия: " + lesson.rawText());
            }
        }
    }

    private boolean validText(String value, int maxLength) {
        return value != null && !value.isBlank() && value.strip().length() <= maxLength;
    }

    private boolean validOptionalText(String value, int maxLength) {
        return value == null || value.strip().length() <= maxLength;
    }

    private ResponseStatusException rejected(String message) {
        return new ResponseStatusException(HttpStatus.valueOf(422), message);
    }
}
