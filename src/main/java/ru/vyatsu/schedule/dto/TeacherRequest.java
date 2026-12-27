package ru.vyatsu.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeacherRequest(
    @NotBlank @Size(max = 100) String surname,
    @NotBlank @Size(max = 10) String initials
) {}
