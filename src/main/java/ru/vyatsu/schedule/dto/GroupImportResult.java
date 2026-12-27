package ru.vyatsu.schedule.dto;

public record GroupImportResult(
    int groupsFound,
    int groupsCreated,
    int groupsUpdated,
    int groupsUnchanged
) {}
