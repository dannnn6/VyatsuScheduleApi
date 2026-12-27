package ru.vyatsu.schedule.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public record LessonRequest(
    @NotBlank @Size(max = 300) String title,
    @Size(max = 50) String lessonType,
    @NotNull LocalDate lessonDate,
    @NotNull LocalTime startTime,
    @NotNull LocalTime endTime,
    @Positive Long teacherId,
    @NotEmpty Set<@NotNull @Positive Long> groupIds
) {}
