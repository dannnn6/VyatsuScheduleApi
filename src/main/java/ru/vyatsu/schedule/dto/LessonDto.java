package ru.vyatsu.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record LessonDto(
    Long id,
    String title,
    String lessonType,
    LocalDate lessonDate,
    LocalTime startTime,
    LocalTime endTime,
    boolean imported,
    TeacherDto teacher,
    List<StudyGroupDto> groups,
    LessonDetailsDto details
) {}
