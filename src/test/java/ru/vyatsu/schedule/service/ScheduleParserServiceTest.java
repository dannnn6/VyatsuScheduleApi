package ru.vyatsu.schedule.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.parser.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ScheduleParserServiceTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate END = LocalDate.of(2026, 12, 20);
    private MockedConstruction<VyatsuDownloader> downloadMock;
    private MockedConstruction<PdfScheduleParser> pdfMock;
    private VyatsuDownloader downloader;
    private PdfScheduleParser pdfParser;
    private ScheduleParserService service;

    @BeforeEach
    void setUp() throws Exception {
        byte[] html;
        try (InputStream input = getClass().getResourceAsStream("/html/catalog.html")) {
            assertNotNull(input);
            html = input.readAllBytes();
        }

        // Заменяем только HTTP-загрузчик и чтение PDF, оставляя настоящий разбор каталога.
        downloadMock = mockConstruction(VyatsuDownloader.class, (mock, context) -> {
            when(mock.downloadCatalog()).thenReturn(html);
            when(mock.downloadPdf(any(PublishedPeriod.class))).thenReturn(new byte[]{1, 2, 3});
        });
        pdfMock = mockConstruction(PdfScheduleParser.class, (mock, context) ->
            when(mock.parse(any(byte[].class), any(CatalogGroup.class), any(PublishedPeriod.class)))
                .thenAnswer(invocation -> {
                    CatalogGroup group = invocation.getArgument(1);
                    PublishedPeriod period = invocation.getArgument(2);
                    return new ParsedSchedule(group.externalId(), group.name(), period, 0, List.of(), List.of());
                }));

        service = new ScheduleParserService();
        downloader = downloadMock.constructed().getFirst();
        pdfParser = pdfMock.constructed().getFirst();
    }

    @AfterEach
    void tearDown() {
        if (pdfMock != null) {
            pdfMock.close();
        }
        if (downloadMock != null) {
            downloadMock.close();
        }
    }

    @Test
    void filtersGroupsAndReusesCachedCatalog() throws Exception {
        GroupCatalog all = service.findGroups(null);
        assertEquals(2, all.groups().size());

        GroupCatalog filtered = service.findGroups("  фиб-3301-51 ");
        assertEquals(1, filtered.groups().size());
        assertEquals("26248", filtered.groups().getFirst().externalId());
        assertSame(all, service.findGroups("  "));
        assertSame(all, service.getCatalog());
        verify(downloader, times(1)).downloadCatalog();
    }

    @Test
    void selectsExactPublishedPeriod() throws Exception {
        ParsedSchedule result = service.parseSchedule("26248", START, END, 1);
        assertEquals(START, result.period().start());
        assertEquals(END, result.period().end());
        verify(downloader).downloadPdf(result.period());
        verify(pdfParser).parse(any(byte[].class), argThat(group -> group.externalId().equals("26248")), eq(result.period()));
    }

    @Test
    void selectsLatestPeriodWhenDatesAreMissing() throws Exception {
        ParsedSchedule result = service.parseSchedule("26248", null, null, null);
        assertEquals(LocalDate.of(2026, 12, 21), result.period().start());
        assertEquals(LocalDate.of(2026, 12, 27), result.period().end());
    }

    @Test
    void rejectsInvalidDatesAndSemesterBeforeNetworkRequest() throws Exception {
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, null, null)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", END, START, null)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, END, 3)).getStatusCode());

        verify(downloader, never()).downloadCatalog();
        verify(downloader, never()).downloadPdf(any());
    }

    @Test
    void rejectsUnknownGroupOrUnpublishedPeriod() throws Exception {
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("999", START, END, null)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START.plusDays(1), END, 1)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, END, 2)).getStatusCode());
        verify(downloader, never()).downloadPdf(any());
    }

    @Test
    void requiresSemesterForAmbiguousPublication() throws Exception {
        when(downloader.downloadCatalog()).thenReturn("""
            <div>ФИб-3301-51-00
              <a href="/reports/schedule/Group/26248_1_07122026_20122026.pdf">1</a>
              <a href="/reports/schedule/Group/26248_2_07122026_20122026.pdf">2</a>
            </div>
            """.getBytes(StandardCharsets.UTF_8));
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, END, null)).getStatusCode());
        assertEquals(2, service.parseSchedule("26248", START, END, 2).period().semester());
    }

    @Test
    void returns502WhenCatalogDownloadFails() throws Exception {
        when(downloader.downloadCatalog()).thenThrow(new IOException("HTTP 503"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class, service::getCatalog);
        assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
        assertEquals("Не удалось получить каталог ВятГУ", error.getReason());
    }

    @Test
    void returns502WhenPdfDownloadFails() throws Exception {
        when(downloader.downloadPdf(any())).thenThrow(new IOException("HTTP 503"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, END, 1));
        assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
        assertEquals("Не удалось скачать или разобрать PDF ВятГУ", error.getReason());
        verifyNoInteractions(pdfParser);
    }

    @Test
    void returns502WhenPdfParsingFails() throws Exception {
        when(pdfParser.parse(any(byte[].class), any(), any())).thenThrow(new IOException("Повреждённый PDF"));
        assertEquals(HttpStatus.BAD_GATEWAY, assertThrows(ResponseStatusException.class,
            () -> service.parseSchedule("26248", START, END, 1)).getStatusCode());
    }

    @Test
    void preservesInterruptedStatus() throws Exception {
        when(downloader.downloadCatalog()).thenThrow(new InterruptedException("Тест"));
        try {
            ResponseStatusException error = assertThrows(ResponseStatusException.class, service::getCatalog);
            assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
