package ru.vyatsu.schedule.parser;

import java.util.List;

public record ParsedSchedule(
    String externalId,
    String groupName,
    PublishedPeriod period,
    int lessonsCount,
    List<ParsedLesson> lessons,
    List<String> issues
) {}
