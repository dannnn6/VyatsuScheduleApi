package ru.vyatsu.schedule.integration;

import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.beans.factory.annotation.Autowired;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.parser.VyatsuDownloader;
import ru.vyatsu.schedule.service.LessonService;
import ru.vyatsu.schedule.service.ScheduleImportService;
import ru.vyatsu.schedule.service.ScheduleImportWriter;
import ru.vyatsu.schedule.service.ScheduleParserService;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OfflineImportTest extends IntegrationTestBase {

    @Autowired private ScheduleImportWriter writer;
    @Autowired private LessonService lessons;

    private byte[] resource(String path) throws IOException {
        try (InputStream input = getClass().getResourceAsStream(path)) {
            assertNotNull(input);
            return input.readAllBytes();
        }
    }

    @Test
    void importsLocalHtmlAndPdfThroughRealParserAndWriter() throws Exception {
        byte[] html = resource("/html/catalog.html");
        byte[] pdf = resource("/pdf/schedule.pdf");

        // Подменяется только сеть. Jsoup, Tabula, PDFBox и Hibernate работают реально.
        try (MockedConstruction<VyatsuDownloader> mock = mockConstruction(
            VyatsuDownloader.class, (downloader, context) -> {
                when(downloader.downloadCatalog()).thenReturn(html);
                when(downloader.downloadPdf(any())).thenReturn(pdf);
            })) {
            ScheduleParserService parser = new ScheduleParserService();
            ScheduleImportService importer = new ScheduleImportService(parser, writer);
            LocalDate start = LocalDate.of(2026, 12, 7);
            LocalDate end = LocalDate.of(2026, 12, 20);

            ScheduleImportResult result = importer.importSchedule("26248", start, end, 1, false);
            assertEquals(2, result.lessonsCreated());
            assertEquals(2, result.teachersCreated());

            assertEquals(List.of("Программирование", "Базы данных"),
                lessons.findByGroup(result.groupId(), start, end).stream().map(lesson -> lesson.title()).toList());

            ScheduleImportResult repeat = importer.importSchedule("26248", start, end, 1, false);
            assertEquals(2, repeat.lessonsUnchanged());
            assertEquals(0, repeat.lessonsCreated());

            assertEquals(1, count("study_groups"));
            assertEquals(2, count("teachers"));
            assertEquals(2, count("lessons"));
            assertEquals(2, count("lesson_groups"));
            assertEquals(2, count("lesson_details"));

            verify(mock.constructed().getFirst(), times(1)).downloadCatalog();
            verify(mock.constructed().getFirst(), times(2)).downloadPdf(any());
        }
    }
}
