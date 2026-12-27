package ru.vyatsu.schedule.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LessonDetailsRequest(
    @NotNull @Positive Long lessonId,
    @Size(max = 50) String room,
    @Size(max = 10) String subgroup,
    @Size(max = 500) String note
) {}
