package ru.vyatsu.schedule.parser;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class VyatsuDownloaderTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "http://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https://example.org/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https://old.vyatsu.ru/other.pdf",
        "https://old.vyatsu.ru:444/reports/schedule/Group/26248_1_07122026_20122026.pdf"
    })
    void rejectsInvalidPdfUrlWithoutNetwork(String url) {
        VyatsuDownloader downloader = new VyatsuDownloader();
        LocalDate day = LocalDate.of(2026, 12, 7);
        PublishedPeriod period = new PublishedPeriod(1, day, day.plusDays(13), url);
        IOException error = assertThrows(IOException.class, () -> downloader.downloadPdf(period));
        assertEquals("Недопустимый адрес PDF", error.getMessage());
    }
}
