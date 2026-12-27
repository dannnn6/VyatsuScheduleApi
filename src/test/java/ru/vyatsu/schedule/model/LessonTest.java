package ru.vyatsu.schedule.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LessonTest {

    @Test
    void groupRelationshipIsBidirectional() {
        Lesson lesson = new Lesson();
        StudyGroup group = new StudyGroup();

        lesson.addGroup(group);
        lesson.addGroup(group);
        assertEquals(1, lesson.getGroups().size());
        assertEquals(1, group.getLessons().size());
        assertTrue(group.getLessons().contains(lesson));

        lesson.removeGroup(group);
        assertTrue(lesson.getGroups().isEmpty());
        assertTrue(group.getLessons().isEmpty());
    }

    @Test
    void replacingDetailsDisconnectsOldObject() {
        Lesson lesson = new Lesson();
        LessonDetails first = new LessonDetails();
        LessonDetails second = new LessonDetails();

        lesson.setDetails(first);
        assertSame(lesson, first.getLesson());
        assertSame(first, lesson.getDetails());

        lesson.setDetails(second);
        assertNull(first.getLesson());
        assertSame(lesson, second.getLesson());

        lesson.setDetails(null);
        assertNull(second.getLesson());
        assertNull(lesson.getDetails());
    }

    @Test
    void settingSameDetailsKeepsBothSidesLinked() {
        Lesson lesson = new Lesson();
        LessonDetails details = new LessonDetails();
        lesson.setDetails(details);
        lesson.setDetails(details);
        assertSame(lesson, details.getLesson());
        assertSame(details, lesson.getDetails());
    }
}
