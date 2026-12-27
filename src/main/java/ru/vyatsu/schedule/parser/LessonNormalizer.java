package ru.vyatsu.schedule.parser;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Pattern;

public class LessonNormalizer {

    private static final List<String> LESSON_TYPES = List.of(
        "Лабораторная работа", "Практическое занятие", "Контрольная работа",
        "Дифференцированный зачёт", "Дифференцированный зачет",
        "Лекция", "Семинар", "Консультация", "Зачёт", "Зачет", "Экзамен", "Практика"
    );

    private static final Pattern TYPE = Pattern.compile(
        "(?<!\\p{L})(?:" + String.join("|", LESSON_TYPES) + ")(?!\\p{L})",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Pattern SUBGROUP = Pattern.compile(
        "^\\s*,?\\s*(\\d+)\\s*подгруп\\p{L}*\\s*",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Pattern TEACHER = Pattern.compile(
        "([А-ЯЁ][а-яё]+(?:[-][А-ЯЁ][а-яё]+)*)\\s+([А-ЯЁ])\\.\\s*([А-ЯЁ])\\."
    );

    private static final Pattern SPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    static String clean(String text) {
        return SPACE.matcher(GroupNames.normalize(text)).replaceAll(" ").strip();
    }

    // Некоторые ячейки содержат несколько занятий с повтором названия группы.
    public List<String> splitLessons(String rawText) {
        String text = clean(rawText);
        List<String> result = new ArrayList<>();
        var matcher = GroupNames.NAME.matcher(text);
        int start = 0;

        while (matcher.find()) {
            int next = matcher.start();
            if (next > start) {
                String part = text.substring(start, next).strip();
                if (!part.isEmpty()) {
                    result.add(part);
                }
            }
            start = next;
        }

        String last = text.substring(start).strip();
        if (!last.isEmpty()) {
            result.add(last);
        }
        return result;
    }

    public ParsedLesson normalize(
        String raw, String defaultGroup, LocalDate day,
        LocalTime startTime, LocalTime endTime
    ) {
        String text = clean(raw);
        String group = defaultGroup;
        String subgroup = null;

        var groupMatcher = GroupNames.NAME.matcher(text);
        if (groupMatcher.lookingAt()) {
            group = GroupNames.normalize(groupMatcher.group());
            text = text.substring(groupMatcher.end()).strip();
        }

        var subgroupMatcher = SUBGROUP.matcher(text);
        if (subgroupMatcher.find()) {
            subgroup = subgroupMatcher.group(1);
            text = text.substring(subgroupMatcher.end()).strip();
        } else if (text.startsWith(",")) {
            text = text.substring(1).strip();
        }

        String lessonType = null;
        int typeStart = -1;
        int typeEnd = -1;

        // Выбираем последнюю подходящую форму занятия перед преподавателем.
        // Например, название элективной дисциплины само может содержать
        // слова "Практическое занятие".
        int teacherPosition = text.length();
        var teacherInText = TEACHER.matcher(text);
        if (teacherInText.find()) {
            teacherPosition = teacherInText.start();
        }

        var typeMatcher = TYPE.matcher(text);
        while (typeMatcher.find()) {
            if (typeMatcher.end() <= teacherPosition) {
                String found = typeMatcher.group();
                lessonType = LESSON_TYPES.stream()
                    .filter(type -> type.equalsIgnoreCase(found))
                    .findFirst().orElse(found);
                typeStart = typeMatcher.start();
                typeEnd = typeMatcher.end();
            }
        }

        String title = typeStart < 0 ? text : text.substring(0, typeStart).strip();
        String surname = null;
        String initials = null;
        String room = null;

        if (typeEnd >= 0) {
            String right = text.substring(typeEnd).strip();
            var teacherMatcher = TEACHER.matcher(right);
            if (teacherMatcher.find()) {
                surname = teacherMatcher.group(1);
                initials = teacherMatcher.group(2) + "." + teacherMatcher.group(3) + ".";
                String after = right.substring(teacherMatcher.end()).strip();
                if (!after.isEmpty() && after.length() <= 50
                    && !TEACHER.matcher(after).find()) {
                    room = after.replaceAll("\\s*-\\s*", "-");
                }
            } else if (right.matches("[0-9]+\\s*-\\s*[0-9]+[А-Яа-яA-Za-z]?")) {
                room = right.replaceAll("\\s*-\\s*", "-");
            }
        }

        return new ParsedLesson(
            day, startTime, endTime, group, subgroup, title,
            lessonType, surname, initials, room, raw
        );
    }
}
