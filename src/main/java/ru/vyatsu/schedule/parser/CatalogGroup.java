package ru.vyatsu.schedule.parser;

import java.util.List;

public record CatalogGroup(
    String externalId,
    String name,
    List<PublishedPeriod> periods
) {}
