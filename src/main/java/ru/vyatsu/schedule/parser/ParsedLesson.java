package ru.vyatsu.schedule.parser;

import java.time.LocalDate;
import java.time.LocalTime;

public record ParsedLesson(
    LocalDate lessonDate,
    LocalTime startTime,
    LocalTime endTime,
    String groupName,
    String subgroup,
    String title,
    String lessonType,
    String teacherSurname,
    String teacherInitials,
    String room,
    String rawText
) {}
