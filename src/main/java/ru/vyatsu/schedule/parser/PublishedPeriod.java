package ru.vyatsu.schedule.parser;

import java.time.LocalDate;

public record PublishedPeriod(
    int semester,
    LocalDate start,
    LocalDate end,
    String url
) {}
