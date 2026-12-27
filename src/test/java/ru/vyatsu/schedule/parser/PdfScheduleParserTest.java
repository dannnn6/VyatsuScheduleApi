package ru.vyatsu.schedule.parser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfScheduleParserTest {

    private final PdfScheduleParser parser = new PdfScheduleParser();
    private final PublishedPeriod period = new PublishedPeriod(
        1, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 20),
        "https://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf");
    private final CatalogGroup group = new CatalogGroup("26248", "ФИб-3301-51-00", List.of(period));

    @Test
    void readsLocalPdfTableAndLessonFields() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/pdf/schedule.pdf")) {
            assertNotNull(input);
            ParsedSchedule schedule = parser.parse(input.readAllBytes(), group, period);

            assertEquals("26248", schedule.externalId());
            assertEquals(2, schedule.lessonsCount());
            assertTrue(schedule.issues().isEmpty(), schedule.issues().toString());

            ParsedLesson first = schedule.lessons().getFirst();
            assertEquals("Программирование", first.title());
            assertEquals(period.start(), first.lessonDate());
            assertEquals(LocalTime.of(8, 20), first.startTime());
            assertEquals("Иванов", first.teacherSurname());
            assertEquals("14-202", first.room());

            ParsedLesson second = schedule.lessons().get(1);
            assertEquals("Базы данных", second.title());
            assertEquals(period.start().plusDays(1), second.lessonDate());
            assertEquals("1", second.subgroup());
            assertEquals("Петров", second.teacherSurname());
        }
    }

    @Test
    void rejectsPdfWithoutScheduleDates() throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.save(bytes);
            assertThrows(IOException.class, () -> parser.parse(bytes.toByteArray(), group, period));
        }
    }

    @Test
    void rejectsCorruptedPdf() {
        assertThrows(IOException.class, () -> parser.parse(new byte[]{1, 2, 3}, group, period));
    }
}
