package ru.vyatsu.schedule.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LessonNormalizerTest {

    private static final String GROUP = "ФИб-3301-51-00";
    private static final LocalDate DATE = LocalDate.of(2026, 12, 7);
    private final LessonNormalizer normalizer = new LessonNormalizer();

    private ParsedLesson normalize(String text) {
        return normalizer.normalize(text, GROUP, DATE, LocalTime.of(8, 20), LocalTime.of(9, 55));
    }

    @Test
    void parsesAllLessonFields() {
        String raw = "ФИб-3301-51-00, 1 подгруппа Базы данных Лабораторная работа Иванов И. И. 14 - 202";
        ParsedLesson lesson = normalize(raw);

        assertEquals(GROUP, lesson.groupName());
        assertEquals(DATE, lesson.lessonDate());
        assertEquals(LocalTime.of(8, 20), lesson.startTime());
        assertEquals(LocalTime.of(9, 55), lesson.endTime());
        assertEquals("1", lesson.subgroup());
        assertEquals("Базы данных", lesson.title());
        assertEquals("Лабораторная работа", lesson.lessonType());
        assertEquals("Иванов", lesson.teacherSurname());
        assertEquals("И.И.", lesson.teacherInitials());
        assertEquals("14-202", lesson.room());
        assertEquals(raw, lesson.rawText());
    }

    @Test
    void usesDefaultGroupAndChoosesLastLessonTypeBeforeTeacher() {
        ParsedLesson lesson = normalize("Практическое занятие по математике Лекция Иванов И.И. 14-202");
        assertEquals(GROUP, lesson.groupName());
        assertNull(lesson.subgroup());
        assertEquals("Практическое занятие по математике", lesson.title());
        assertEquals("Лекция", lesson.lessonType());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Лекция", "Семинар", "Экзамен", "Дифференцированный зачёт", "Практическое занятие"})
    void recognizesDifferentLessonTypes(String type) {
        ParsedLesson lesson = normalize("Системный анализ " + type + " Иванов И.И. 14-202");
        assertEquals(type, lesson.lessonType());
        assertEquals("Системный анализ", lesson.title());
    }

    @Test
    void splitsTwoLessonsInOneCell() {
        String first = GROUP + " Математика Лекция Иванов И.И.";
        String second = GROUP + " Программирование Практическое занятие Петров П.П.";
        List<String> parts = normalizer.splitLessons(first + "\n" + second);
        assertEquals(List.of(first, second), parts);
        assertEquals("Программирование", normalize(parts.get(1)).title());
    }

    @Test
    void handlesMissingTeacherAndUnknownType() {
        ParsedLesson missing = normalize("Математика Лекция 14-202");
        assertNull(missing.teacherSurname());
        assertEquals("14-202", missing.room());

        ParsedLesson unknown = normalize("Неизвестный формат");
        assertNull(unknown.lessonType());
        assertEquals("Неизвестный формат", unknown.title());
    }

    @Test
    void normalizesUnicodeDashesAndSpaces() {
        ParsedLesson lesson = normalize("ФИб–3301–51–00\u00a0 Математика\nЛекция Иванов И.И. 14–202");
        assertEquals(GROUP, lesson.groupName());
        assertEquals("14-202", lesson.room());
        assertEquals("Математика", lesson.title());
        assertTrue(normalizer.splitLessons("   ").isEmpty());
    }

    @Test
    void removesCommaAfterGroupWithoutSubgroup() {
        ParsedLesson lesson = normalize(GROUP + ", Математика Лекция Иванов И.И. 14-202");
        assertEquals(GROUP, lesson.groupName());
        assertNull(lesson.subgroup());
        assertEquals("Математика", lesson.title());
    }

    @Test
    void ignoresLessonTypeAfterTeacher() {
        ParsedLesson lesson = normalize("Математика Иванов И.И. Лекция");
        assertNull(lesson.lessonType());
        assertEquals("Математика Иванов И.И. Лекция", lesson.title());
    }

    @Test
    void ignoresTextThatIsNotRoom() {
        ParsedLesson missing = normalize("Математика Лекция дистанционно");
        assertNull(missing.teacherSurname());
        assertNull(missing.room());

        ParsedLesson tooLong = normalize("Математика Лекция Иванов И.И. " + "а".repeat(51));
        assertEquals("Иванов", tooLong.teacherSurname());
        assertNull(tooLong.room());

        ParsedLesson twoTeachers = normalize("Математика Лекция Иванов И.И. Петров П.П. 14-202");
        assertEquals("Иванов", twoTeachers.teacherSurname());
        assertNull(twoTeachers.room());
    }

    @Test
    void recognizesDoubleSurnameAndRoomWithoutTeacher() {
        ParsedLesson lesson = normalize("Математика Лекция Иванова-Петрова И.И. 14-202А");
        assertEquals("Иванова-Петрова", lesson.teacherSurname());
        assertEquals("14-202А", lesson.room());

        ParsedLesson withoutTeacher = normalize("Математика Лекция 14 - 202А");
        assertNull(withoutTeacher.teacherSurname());
        assertEquals("14-202А", withoutTeacher.room());
    }
}
