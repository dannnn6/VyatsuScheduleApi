package ru.vyatsu.schedule.dto;

import java.time.LocalDate;

public record ScheduleImportResult(
    Long groupId,
    String externalId,
    String groupName,
    LocalDate start,
    LocalDate end,
    int semester,
    boolean groupCreated,
    boolean groupUpdated,
    int lessonsParsed,
    int duplicatesInPdf,
    int teachersCreated,
    int lessonsCreated,
    int lessonsUnchanged,
    int manualMatches,
    int lessonsLinked,
    int lessonsUnlinked,
    int lessonsDeleted
) {}
