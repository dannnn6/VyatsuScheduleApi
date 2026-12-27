package ru.vyatsu.schedule.parser;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

final class GroupNames {

    // Формат названия группы из действующего Python-парсера.
    static final Pattern NAME = Pattern.compile(
        "(?<![\\w-])[^\\W\\d_][\\w.]*(?:[-\\u2010-\\u2015][^\\W\\d_][\\w.]*)*" +
        "[-\\u2010-\\u2015]\\d{4}[-\\u2010-\\u2015]\\d{2}[-\\u2010-\\u2015]\\d{2}(?![\\w-])",
        Pattern.UNICODE_CHARACTER_CLASS
    );

    private GroupNames() {}

    static String normalize(String text) {
        return text.replaceAll("[\\u2010-\\u2015]", "-");
    }

    static Set<String> findAll(String text) {
        Set<String> names = new LinkedHashSet<>();
        var matcher = NAME.matcher(text);
        while (matcher.find()) {
            names.add(normalize(matcher.group()));
        }
        return names;
    }
}
