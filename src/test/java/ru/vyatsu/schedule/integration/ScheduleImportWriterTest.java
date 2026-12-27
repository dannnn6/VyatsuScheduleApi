package ru.vyatsu.schedule.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.parser.*;
import ru.vyatsu.schedule.service.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleImportWriterTest extends IntegrationTestBase {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 7);
    private static final String GROUP_A = "ФИб-3301-51-00";
    private static final String GROUP_B = "ФИб-3301-52-00";

    @Autowired private ScheduleImportWriter writer;
    @Autowired private TeacherService teachers;
    @Autowired private StudyGroupService groups;
    @Autowired private LessonService lessons;
    @Autowired private LessonDetailsService details;

    private PublishedPeriod period(String id) {
        return new PublishedPeriod(1, DAY, DAY.plusDays(13),
            "https://old.vyatsu.ru/reports/schedule/Group/" + id + "_1_07122026_20122026.pdf");
    }

    private CatalogGroup catalogGroup(String id, String name) {
        return new CatalogGroup(id, name, List.of(period(id)));
    }

    private ParsedLesson parsed(String group, String title, String subgroup) {
        return new ParsedLesson(DAY, LocalTime.of(8, 20), LocalTime.of(9, 55),
            group, subgroup, title, "Лекция", "Иванов", "И.И.", "14-202", title);
    }

    private ParsedSchedule schedule(String id, String name, ParsedLesson... lessons) {
        return new ParsedSchedule(id, name, period(id), lessons.length, List.of(lessons), List.of());
    }

    private void assertCounts(long groupCount, long teacherCount, long lessonCount, long linkCount, long detailCount) {
        assertEquals(groupCount, count("study_groups"));
        assertEquals(teacherCount, count("teachers"));
        assertEquals(lessonCount, count("lessons"));
        assertEquals(linkCount, count("lesson_groups"));
        assertEquals(detailCount, count("lesson_details"));
    }

    @Test
    void importsCatalogAndUpdatesNamesWithoutDuplicates() {
        GroupCatalog first = new GroupCatalog(List.of(catalogGroup("101", GROUP_A), catalogGroup("102", GROUP_B)), List.of());
        GroupImportResult created = writer.saveGroups(first);
        assertEquals(2, created.groupsCreated());
        assertEquals(0, created.groupsUpdated());

        GroupCatalog renamed = new GroupCatalog(
            List.of(catalogGroup("101", "Новое название"), catalogGroup("102", GROUP_B)), List.of());
        GroupImportResult updated = writer.saveGroups(renamed);
        assertEquals(1, updated.groupsUpdated());
        assertEquals(1, updated.groupsUnchanged());
        assertEquals(0, updated.groupsCreated());
        assertEquals("Новое название", jdbc.queryForObject("SELECT name FROM study_groups WHERE external_id = '101'", String.class));
        assertCounts(2, 0, 0, 0, 0);
    }

    @Test
    void catalogConflictRollsBackEarlierInsert() {
        groups.create(new StudyGroupRequest(null, GROUP_B));
        GroupCatalog catalog = new GroupCatalog(
            List.of(catalogGroup("101", GROUP_A), catalogGroup("102", GROUP_B)), List.of());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> writer.saveGroups(catalog));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertCounts(1, 0, 0, 0, 0);
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM study_groups WHERE external_id IS NOT NULL", Long.class));
    }

    @Test
    void rejectsCatalogWarningsAndInvalidGroup() {
        GroupCatalog warnings = new GroupCatalog(List.of(catalogGroup("101", GROUP_A)), List.of("Нет ссылки"));
        assertEquals(422, assertThrows(ResponseStatusException.class, () -> writer.saveGroups(warnings))
            .getStatusCode().value());
        GroupCatalog invalid = new GroupCatalog(List.of(catalogGroup("abc", GROUP_A)), List.of());
        assertEquals(422, assertThrows(ResponseStatusException.class, () -> writer.saveGroups(invalid))
            .getStatusCode().value());
        assertCounts(0, 0, 0, 0, 0);
    }

    @Test
    void importsLessonsAndDoesNotDuplicateOnRepeat() {
        ParsedLesson lecture = parsed(GROUP_A, "Программирование", null);
        ParsedLesson practice = parsed(GROUP_A, "Базы данных", "1");
        ParsedSchedule data = schedule("101", GROUP_A, lecture, practice, lecture);

        ScheduleImportResult first = writer.saveSchedule(data, false);
        assertTrue(first.groupCreated());
        assertEquals(3, first.lessonsParsed());
        assertEquals(1, first.duplicatesInPdf());
        assertEquals(1, first.teachersCreated());
        assertEquals(2, first.lessonsCreated());
        assertCounts(1, 1, 2, 2, 2);

        ScheduleImportResult repeated = writer.saveSchedule(data, false);
        assertEquals(first.groupId(), repeated.groupId());
        assertFalse(repeated.groupCreated());
        assertEquals(2, repeated.lessonsUnchanged());
        assertEquals(0, repeated.lessonsCreated());
        assertEquals(0, repeated.teachersCreated());
        assertTrue(lessons.findByGroup(first.groupId(), DAY, DAY).stream().allMatch(LessonDto::imported));
        assertCounts(1, 1, 2, 2, 2);
    }

    @Test
    void sharedLectureIsLinkedToBothGroups() {
        ScheduleImportResult first = writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Лекция", null)), false);
        ScheduleImportResult second = writer.saveSchedule(schedule("102", GROUP_B, parsed(GROUP_B, "Лекция", null)), false);

        assertEquals(1, second.lessonsLinked());
        assertEquals(0, second.lessonsCreated());
        assertCounts(2, 1, 1, 2, 1);
        assertEquals(lessons.findByGroup(first.groupId(), DAY, DAY).getFirst().id(),
            lessons.findByGroup(second.groupId(), DAY, DAY).getFirst().id());
    }

    @Test
    void subgroupsAreNotMergedBetweenGroups() {
        writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Практика", "1")), false);
        ScheduleImportResult second = writer.saveSchedule(schedule("102", GROUP_B, parsed(GROUP_B, "Практика", "1")), false);

        assertEquals(0, second.lessonsLinked());
        assertEquals(1, second.lessonsCreated());
        assertCounts(2, 1, 2, 2, 2);
    }

    @Test
    void missingLessonRequiresConfirmationAndRollsBackRename() {
        writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Первая", null), parsed(GROUP_A, "Вторая", null)), false);
        String renamed = "Новое название";

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () ->
            writer.saveSchedule(schedule("101", renamed, parsed(renamed, "Первая", null)), false));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertCounts(1, 1, 2, 2, 2);
        assertEquals(GROUP_A, jdbc.queryForObject("SELECT name FROM study_groups WHERE external_id='101'", String.class));
    }

    @Test
    void replacesMissingLessonAndDeletesDependentDetails() {
        writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Первая", null), parsed(GROUP_A, "Вторая", null)), false);

        ScheduleImportResult result = writer.saveSchedule(
            schedule("101", GROUP_A, parsed(GROUP_A, "Первая", null)), true);
        assertEquals(1, result.lessonsUnchanged());
        assertEquals(1, result.lessonsUnlinked());
        assertEquals(1, result.lessonsDeleted());
        assertCounts(1, 1, 1, 1, 1);
    }

    @Test
    void removingSharedLectureKeepsOtherGroup() {
        writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Общая", null), parsed(GROUP_A, "Первая", null)), false);
        ScheduleImportResult second = writer.saveSchedule(schedule("102", GROUP_B, parsed(GROUP_B, "Общая", null)), false);

        ScheduleImportResult updated = writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Первая", null)), true);
        assertEquals(1, updated.lessonsUnlinked());
        assertEquals(0, updated.lessonsDeleted());
        assertEquals("Общая", lessons.findByGroup(second.groupId(), DAY, DAY).getFirst().title());
        assertCounts(2, 1, 2, 2, 2);
    }

    @Test
    void matchesManualLessonAndPreservesItOnReplacement() {
        long group = groups.create(new StudyGroupRequest("101", GROUP_A)).id();
        long teacher = teachers.create(new TeacherRequest("Иванов", "И.И.")).id();
        long lesson = lessons.create(new LessonRequest("Ручная пара", "Лекция", DAY,
            LocalTime.of(8, 20), LocalTime.of(9, 55), teacher, Set.of(group))).id();
        details.create(new LessonDetailsRequest(lesson, "14-202", null, "Ручное примечание"));

        ScheduleImportResult matched = writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Ручная пара", null)), false);
        assertEquals(1, matched.manualMatches());
        assertEquals(0, matched.lessonsCreated());

        ScheduleImportResult newPdf = writer.saveSchedule(schedule("101", GROUP_A, parsed(GROUP_A, "Новая", null)), true);
        assertEquals(0, newPdf.lessonsDeleted());
        assertFalse(lessons.findById(lesson).imported());
        assertEquals("Ручное примечание", lessons.findDetails(lesson).note());
        assertCounts(1, 1, 2, 2, 2);
    }

    @Test
    void rejectsIncompleteOrInconsistentParserResults() {
        ParsedLesson lesson = parsed(GROUP_A, "Лекция", null);
        ParsedSchedule warnings = new ParsedSchedule("101", GROUP_A, period("101"), 1,
            List.of(lesson), List.of("Не распознана строка"));
        ParsedSchedule wrongCount = new ParsedSchedule("101", GROUP_A, period("101"), 2, List.of(lesson), List.of());
        ParsedSchedule wrongGroup = schedule("101", GROUP_A, parsed(GROUP_B, "Лекция", null));

        for (ParsedSchedule invalid : List.of(warnings, wrongCount, wrongGroup, schedule("101", GROUP_A))) {
            ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> writer.saveSchedule(invalid, true));
            assertEquals(422, error.getStatusCode().value());
        }
        assertCounts(0, 0, 0, 0, 0);
    }

    @Test
    void normalizesTextWhenMatchingLessonsAndTeachers() {
        ParsedLesson first = parsed(GROUP_A, "Базы данных", null);
        writer.saveSchedule(schedule("101", GROUP_A, first), false);
        ParsedLesson changedFormatting = new ParsedLesson(DAY, first.startTime(), first.endTime(), GROUP_A,
            null, " БАЗЫ   ДАННЫХ ", "лекция", "иванов", "И. И.", "14 - 202", "Текст");

        ScheduleImportResult repeated = writer.saveSchedule(schedule("101", GROUP_A, changedFormatting), false);
        assertEquals(1, repeated.lessonsUnchanged());
        assertCounts(1, 1, 1, 1, 1);
    }
}
