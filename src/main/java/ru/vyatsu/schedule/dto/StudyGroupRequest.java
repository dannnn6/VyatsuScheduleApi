package ru.vyatsu.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudyGroupRequest(
    @Pattern(regexp = "[0-9]{1,20}") String externalId,
    @NotBlank @Size(max = 100) String name
) {}
