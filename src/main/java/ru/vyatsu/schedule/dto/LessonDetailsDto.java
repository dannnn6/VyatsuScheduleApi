package ru.vyatsu.schedule.dto;

public record LessonDetailsDto(
    Long id,
    Long lessonId,
    String room,
    String subgroup,
    String note
) {}
