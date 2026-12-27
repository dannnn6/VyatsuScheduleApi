package ru.vyatsu.schedule.parser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripperByArea;
import technology.tabula.ObjectExtractor;
import technology.tabula.Table;
import technology.tabula.extractors.SpreadsheetExtractionAlgorithm;

import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.time.*;
import java.util.*;
import java.util.regex.Pattern;

public class PdfScheduleParser {

    private static final Pattern DATE = Pattern.compile(
        "^(?:(?:понедельник|вторник|среда|четверг|пятница|суббота|воскресенье)\\s*)?" +
        "(\\d{2})\\.(\\d{2})\\.(\\d{2}|\\d{4})$",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    // Видимые даты в левой части страницы, в том числе в объединённых ячейках.
    private static final Pattern PAGE_DATE = Pattern.compile(
        "(?:понедельник|вторник|среда|четверг|пятница|суббота|воскресенье)\\s*" +
        "(\\d{2})\\.(\\d{2})\\.(\\d{4}|\\d{2})(?!\\d)",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern TIME = Pattern.compile(
        "^(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})$"
    );

    private record TimeSlot(LocalTime start, LocalTime end) {}

    private static class State {
        LocalDate day;
        TimeSlot slot;
        int datesFound;
        final List<ParsedLesson> lessons = new ArrayList<>();
        final List<String> issues = new ArrayList<>();
    }

    private final LessonNormalizer normalizer = new LessonNormalizer();

    public ParsedSchedule parse(
        byte[] pdf, CatalogGroup group, PublishedPeriod period
    ) throws IOException {
        State state = new State();

        try (PDDocument document = PDDocument.load(pdf)) {
            if (document.isEncrypted()) {
                throw new IOException("Зашифрованные PDF не поддерживаются");
            }

            ObjectExtractor extractor = new ObjectExtractor(document);
            SpreadsheetExtractionAlgorithm algorithm = new SpreadsheetExtractionAlgorithm();

            for (int page = 1; page <= document.getNumberOfPages(); page++) {
                List<Table> tables = algorithm.extract(extractor.extract(page));
                tables.sort(Comparator.comparing(Table::getTop).thenComparing(Table::getLeft));

                List<List<String>> pageRows = new ArrayList<>();
                for (Table table : tables) {
                    // Tabula знает границы ячеек, но может потерять повёрнутый текст.
                    // Повторно читаем каждую область через PDFBox.
                    pageRows.addAll(readTable(document, page, table));
                }
                checkPageDates(document, page, pageRows, period, state);
                for (List<String> row : pageRows) {
                    parseRow(row, page, group, period, state);
                }
            }
        }

        if (state.datesFound == 0) {
            throw new IOException("Не удалось распознать даты расписания");
        }

        if (state.lessons.isEmpty()) {
            state.issues.add("Не найдено занятий. Не использовать для автоматической замены расписания.");
        }

        state.lessons.sort(Comparator.comparing(ParsedLesson::lessonDate)
            .thenComparing(ParsedLesson::startTime));

        return new ParsedSchedule(
            group.externalId(), group.name(), period, state.lessons.size(),
            List.copyOf(state.lessons), List.copyOf(state.issues)
        );
    }

    private List<List<String>> readTable(
        PDDocument document, int page, Table table
    ) throws IOException {
        var rows = table.getRows();
        PDFTextStripperByArea reader = new PDFTextStripperByArea();
        reader.setSortByPosition(true);

        for (int r = 0; r < rows.size(); r++) {
            var cells = rows.get(r);
            for (int c = 0; c < cells.size(); c++) {
                var cell = cells.get(c);
                if (cell.getWidth() > 1 && cell.getHeight() > 1) {
                    reader.addRegion(r + "-" + c, new Rectangle2D.Double(
                        cell.getLeft(), cell.getTop(), cell.getWidth(), cell.getHeight()
                    ));
                }
            }
        }

        reader.extractRegions(document.getPage(page - 1));
        Set<String> regions = new HashSet<>(reader.getRegions());
        List<List<String>> result = new ArrayList<>();

        for (int r = 0; r < rows.size(); r++) {
            List<String> texts = new ArrayList<>();
            for (int c = 0; c < rows.get(r).size(); c++) {
                String key = r + "-" + c;
                if (regions.contains(key)) {
                    String text = LessonNormalizer.clean(reader.getTextForRegion(key));
                    if (!text.isEmpty()) {
                        texts.add(text);
                    }
                }
            }

            result.add(texts);
        }
        return result;
    }

    private void checkPageDates(
        PDDocument document, int page, List<List<String>> rows,
        PublishedPeriod period, State state
    ) throws IOException {
        var pdfPage = document.getPage(page - 1);
        PDFTextStripperByArea reader = new PDFTextStripperByArea();
        reader.setSortByPosition(true);
        var bounds = pdfPage.getCropBox();
        reader.addRegion("dayColumn", new Rectangle2D.Double(
            0, 0, bounds.getWidth() * 0.13, bounds.getHeight()
        ));
        reader.extractRegions(pdfPage);
        var matcher = PAGE_DATE.matcher(LessonNormalizer.clean(reader.getTextForRegion("dayColumn")));
        Set<LocalDate> seen = new HashSet<>();
        while (matcher.find()) {
            try {
                LocalDate date = toDate(matcher);
                if (!date.isBefore(period.start()) && !date.isAfter(period.end())) {
                    seen.add(date);
                }
            } catch (DateTimeException ex) {
                state.issues.add("Страница " + page + ": неверная дата в левой колонке");
            }
        }
        Set<LocalDate> inCells = new HashSet<>();
        for (List<String> row : rows) {
            for (String text : row) {
                var date = DATE.matcher(text);
                if (date.matches()) {
                    try {
                        inCells.add(toDate(date));
                    } catch (DateTimeException ex) {
                        // Неверную дату сообщит parseRow.
                    }
                }
            }
        }
        if (!inCells.containsAll(seen)) {
            if (inCells.isEmpty() && seen.size() == 1) {
                LocalDate date = seen.iterator().next();
                if (!date.equals(state.day)) {
                    state.day = date;
                    state.slot = null;
                }
                state.datesFound++;
                state.issues.add("Страница " + page + ": дата " + date
                    + " восстановлена из левой колонки; проверить границу дня");
            } else {
                state.issues.add("Страница " + page
                    + ": часть дат не сопоставлена с ячейками, требуется проверка");
            }
        }
    }

    private LocalDate toDate(java.util.regex.Matcher matcher) {
        int year = Integer.parseInt(matcher.group(3));
        if (year < 100) {
            year += 2000;
        }
        return LocalDate.of(year, Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(1)));
    }

    private void parseRow(
        List<String> texts, int page, CatalogGroup group,
        PublishedPeriod period, State state
    ) {
        boolean header = texts.stream().anyMatch(
            text -> text.equalsIgnoreCase("День") || text.equalsIgnoreCase("Интервал")
        );

        if (!header) {
            List<String> lessonCells = new ArrayList<>();

            for (String text : texts) {
                var dateMatcher = DATE.matcher(text);
                if (dateMatcher.matches()) {
                    // Новая дата всегда сбрасывает предыдущий интервал.
                    state.day = null;
                    state.slot = null;
                    try {
                        LocalDate day = toDate(dateMatcher);

                        if (!day.isBefore(period.start()) && !day.isAfter(period.end())) {
                            state.day = day;
                            state.datesFound++;
                        } else {
                            state.issues.add("Страница " + page + ": дата вне периода: " + day);
                        }
                    } catch (DateTimeException ex) {
                        state.issues.add("Страница " + page + ": неверная дата: " + text);
                    }
                } else {
                    var timeMatcher = TIME.matcher(text);
                    if (timeMatcher.matches()) {
                        state.slot = null;
                        try {
                            LocalTime start = parseTime(timeMatcher.group(1));
                            LocalTime end = parseTime(timeMatcher.group(2));
                            if (end.isAfter(start)) {
                                state.slot = new TimeSlot(start, end);
                            } else {
                                state.issues.add("Страница " + page + ": неверный интервал: " + text);
                            }
                        } catch (DateTimeException ex) {
                            state.issues.add("Страница " + page + ": неверное время: " + text);
                        }
                    } else {
                        lessonCells.add(text);
                    }
                }
            }

            for (String cell : lessonCells) {
                if (state.day != null && state.slot != null) {
                    for (String raw : normalizer.splitLessons(cell)) {
                        ParsedLesson lesson = normalizer.normalize(
                            raw, group.name(), state.day, state.slot.start(), state.slot.end()
                        );

                        if (!lesson.title().isBlank()) {
                            state.lessons.add(lesson);
                            if (lesson.lessonType() == null) {
                                state.issues.add("Не найден тип занятия: " + raw);
                            } else if (lesson.teacherSurname() == null) {
                                state.issues.add("Не найден преподаватель; проверить текст: " + raw);
                            }
                        } else {
                            state.issues.add("Не найдено название занятия: " + raw);
                        }
                    }
                } else {
                    state.issues.add("Пропущена ячейка без даты или времени, страница "
                        + page + ": " + cell);
                }
            }
        }
    }

    private LocalTime parseTime(String value) {
        String[] parts = value.split(":");
        return LocalTime.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }
}
