package ru.vyatsu.schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.*;
import ru.vyatsu.schedule.repository.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LessonService {

    private final LessonRepository repository;
    private final TeacherRepository teacherRepository;
    private final StudyGroupRepository groupRepository;

    public List<LessonDto> findAll() {
        return toDtos(repository.findAll());
    }

    public LessonDto findById(Long id) {
        return DtoMapper.toDto(getLesson(id));
    }

    public List<LessonDto> findByTitle(String title) {
        return toDtos(repository.findByTitleIgnoreCase(title.strip()));
    }

    public List<LessonDto> findByDate(LocalDate date) {
        return toDtos(repository.findByLessonDate(date));
    }

    public List<LessonDto> findByTeacher(Long teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw ApiChecks.notFound("Преподаватель не найден");
        }
        return toDtos(repository.findByTeacher_Id(teacherId));
    }

    public List<LessonDto> findByGroup(Long groupId, LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw ApiChecks.badRequest("Начало периода позже окончания");
        }
        if (!groupRepository.existsById(groupId)) {
            throw ApiChecks.notFound("Группа не найдена");
        }
        return toDtos(repository
            .findDistinctByGroups_IdAndLessonDateBetweenOrderByLessonDateAscStartTimeAsc(
                groupId, start, end
            ));
    }

    public List<StudyGroupDto> findGroups(Long lessonId) {
        return getLesson(lessonId).getGroups().stream()
            .sorted(Comparator.comparing(StudyGroup::getId))
            .map(DtoMapper::toDto)
            .toList();
    }

    public LessonDetailsDto findDetails(Long lessonId) {
        LessonDetails details = getLesson(lessonId).getDetails();
        if (details == null) {
            throw ApiChecks.notFound("Дополнительная информация не найдена");
        }
        return DtoMapper.toDto(details);
    }

    public LessonDto create(LessonRequest request) {
        return save(new Lesson(), request);
    }

    public LessonDto update(Long id, LessonRequest request) {
        return save(getLesson(id), request);
    }

    public LessonDto updateByTitle(String title, LessonRequest request) {
        return save(ApiChecks.single(
            repository.findByTitleIgnoreCase(title.strip())
        ), request);
    }

    public void delete(Long id) {
        deleteLesson(getLesson(id));
    }

    public void deleteByTitle(String title) {
        deleteLesson(ApiChecks.single(
            repository.findByTitleIgnoreCase(title.strip())
        ));
    }

    private Lesson getLesson(Long id) {
        return repository.findById(id).orElseThrow(
            () -> ApiChecks.notFound("Занятие не найдено")
        );
    }

    private LessonDto save(Lesson lesson, LessonRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw ApiChecks.badRequest("Окончание должно быть позже начала");
        }

        Teacher teacher = request.teacherId() == null ? null :
            teacherRepository.findById(request.teacherId()).orElseThrow(
                () -> ApiChecks.notFound("Преподаватель не найден")
            );

        List<StudyGroup> groups = groupRepository.findAllById(request.groupIds());
        if (groups.size() != request.groupIds().size()) {
            throw ApiChecks.notFound("Одна или несколько групп не найдены");
        }

        lesson.setTitle(request.title().strip());
        lesson.setLessonType(ApiChecks.optionalText(request.lessonType()));
        lesson.setLessonDate(request.lessonDate());
        lesson.setStartTime(request.startTime());
        lesson.setEndTime(request.endTime());
        lesson.setTeacher(teacher);

        // Сначала сохраняем занятие, чтобы новый объект уже имел ID.
        lesson = repository.save(lesson);

        for (StudyGroup previous : new HashSet<>(lesson.getGroups())) {
            if (!request.groupIds().contains(previous.getId())) {
                lesson.removeGroup(previous);
            }
        }

        for (StudyGroup group : groups) {
            boolean alreadyLinked = lesson.getGroups().stream()
                .anyMatch(existing -> existing.getId().equals(group.getId()));

            if (!alreadyLinked) {
                lesson.addGroup(group);
            }
        }

        return DtoMapper.toDto(lesson);
    }

    private void deleteLesson(Lesson lesson) {
        for (StudyGroup group : new HashSet<>(lesson.getGroups())) {
            lesson.removeGroup(group);
        }
        repository.delete(lesson);
    }

    private List<LessonDto> toDtos(List<Lesson> lessons) {
        return lessons.stream()
            .sorted(Comparator.comparing(Lesson::getLessonDate)
                .thenComparing(Lesson::getStartTime)
                .thenComparing(Lesson::getId))
            .map(DtoMapper::toDto)
            .toList();
    }
}
