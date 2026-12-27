package ru.vyatsu.schedule.service;

import org.junit.jupiter.api.Test;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoMapperTest {

    @Test
    void mapsLessonWithTeacherGroupsAndDetails() {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setSurname("Иванов");
        teacher.setInitials("И.И.");

        StudyGroup first = new StudyGroup();
        first.setId(3L);
        first.setExternalId("26248");
        first.setName("Группа А");

        StudyGroup second = new StudyGroup();
        second.setId(2L);
        second.setName("Группа Б");

        Lesson lesson = new Lesson();
        lesson.setId(10L);
        lesson.setTitle("Математика");
        lesson.setLessonType("Лекция");
        lesson.setLessonDate(LocalDate.of(2026, 12, 7));
        lesson.setStartTime(LocalTime.of(8, 20));
        lesson.setEndTime(LocalTime.of(9, 55));
        lesson.setImported(true);
        lesson.setTeacher(teacher);
        lesson.addGroup(first);
        lesson.addGroup(second);

        LessonDetails details = new LessonDetails();
        details.setId(5L);
        details.setRoom("14-202");
        details.setSubgroup("1");
        details.setNote("Примечание");
        lesson.setDetails(details);

        LessonDto dto = DtoMapper.toDto(lesson);

        assertEquals(10L, dto.id());
        assertEquals("Математика", dto.title());
        assertEquals("Лекция", dto.lessonType());
        assertEquals(lesson.getLessonDate(), dto.lessonDate());
        assertEquals(lesson.getStartTime(), dto.startTime());
        assertEquals(lesson.getEndTime(), dto.endTime());
        assertTrue(dto.imported());
        assertEquals(new TeacherDto(1L, "Иванов", "И.И."), dto.teacher());
        assertEquals(List.of(new StudyGroupDto(2L, null, "Группа Б"), new StudyGroupDto(3L, "26248", "Группа А")), dto.groups());
        assertEquals(new LessonDetailsDto(5L, 10L, "14-202", "1", "Примечание"), dto.details());
    }

    @Test
    void mapsMissingOptionalRelationships() {
        Lesson lesson = new Lesson();
        LessonDto dto = DtoMapper.toDto(lesson);

        assertNull(dto.teacher());
        assertNull(dto.details());
        assertTrue(dto.groups().isEmpty());
        assertFalse(dto.imported());
    }
}
