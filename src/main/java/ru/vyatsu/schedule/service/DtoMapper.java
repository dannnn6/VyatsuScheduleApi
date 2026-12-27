package ru.vyatsu.schedule.service;

import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.*;

import java.util.Comparator;

public final class DtoMapper {

    private DtoMapper() {}

    public static TeacherDto toDto(Teacher teacher) {
        return new TeacherDto(
            teacher.getId(), teacher.getSurname(), teacher.getInitials()
        );
    }

    public static StudyGroupDto toDto(StudyGroup group) {
        return new StudyGroupDto(
            group.getId(), group.getExternalId(), group.getName()
        );
    }

    public static LessonDetailsDto toDto(LessonDetails details) {
        return new LessonDetailsDto(
            details.getId(),
            details.getLesson().getId(),
            details.getRoom(),
            details.getSubgroup(),
            details.getNote()
        );
    }

    public static LessonDto toDto(Lesson lesson) {
        return new LessonDto(
            lesson.getId(),
            lesson.getTitle(),
            lesson.getLessonType(),
            lesson.getLessonDate(),
            lesson.getStartTime(),
            lesson.getEndTime(),
            lesson.isImported(),
            lesson.getTeacher() == null ? null : toDto(lesson.getTeacher()),
            lesson.getGroups().stream()
                .sorted(Comparator.comparing(StudyGroup::getId))
                .map(DtoMapper::toDto)
                .toList(),
            lesson.getDetails() == null ? null : toDto(lesson.getDetails())
        );
    }
}
