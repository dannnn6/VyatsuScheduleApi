package ru.vyatsu.schedule.parser;

import java.util.List;

public record GroupCatalog(
    List<CatalogGroup> groups,
    List<String> issues
) {}
