package ru.vyatsu.schedule.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VyatsuDownloaderTest {

    private static final String VALID_URL =
        "https://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf";

    private PublishedPeriod period(String url) {
        LocalDate day = LocalDate.of(2026, 12, 7);
        return new PublishedPeriod(1, day, day.plusDays(13), url);
    }

    private VyatsuDownloader downloaderWith(HttpClient client) {
        HttpClient.Builder builder = mock(HttpClient.Builder.class);
        when(builder.connectTimeout(Duration.ofSeconds(10))).thenReturn(builder);
        when(builder.followRedirects(HttpClient.Redirect.NEVER)).thenReturn(builder);
        when(builder.build()).thenReturn(client);

        // Перехватываем только создание HTTP-клиента. Запросы в сеть не уходят.
        try (MockedStatic<HttpClient> factory = mockStatic(HttpClient.class)) {
            factory.when(HttpClient::newBuilder).thenReturn(builder);
            VyatsuDownloader downloader = new VyatsuDownloader();
            verify(builder).connectTimeout(Duration.ofSeconds(10));
            verify(builder).followRedirects(HttpClient.Redirect.NEVER);
            return downloader;
        }
    }

    private static class TrackedStream extends ByteArrayInputStream {
        boolean closed;

        TrackedStream(byte[] data) {
            super(data);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @SuppressWarnings("unchecked")
    private HttpClient respondingWith(int code, InputStream body) throws IOException, InterruptedException {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<InputStream> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(code);
        when(response.body()).thenReturn(body);
        when(client.<InputStream>send(any(HttpRequest.class), any())).thenReturn(response);
        return client;
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "http://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https://example.org/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https://old.vyatsu.ru/other.pdf",
        "https://old.vyatsu.ru:444/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https:/reports/schedule/Group/26248_1_07122026_20122026.pdf",
        "https://user@old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf"
    })
    void rejectsInvalidPdfUrlWithoutNetwork(String url) {
        VyatsuDownloader downloader = new VyatsuDownloader();
        IOException error = assertThrows(IOException.class, () -> downloader.downloadPdf(period(url)));
        assertEquals("Недопустимый адрес PDF", error.getMessage());
    }

    @Test
    void downloadsCatalogAndClosesResponseStream() throws Exception {
        byte[] html = "<html>Тестовый каталог</html>".getBytes(StandardCharsets.UTF_8);
        TrackedStream stream = new TrackedStream(html);
        HttpClient client = respondingWith(200, stream);

        byte[] result = downloaderWith(client).downloadCatalog();

        assertArrayEquals(html, result);
        assertTrue(stream.closed);

        ArgumentCaptor<HttpRequest> request = ArgumentCaptor.forClass(HttpRequest.class);
        verify(client).<InputStream>send(request.capture(), any());
        assertEquals(URI.create(GroupCatalogParser.CATALOG_URL), request.getValue().uri());
        assertEquals("GET", request.getValue().method());
        assertEquals(Duration.ofSeconds(60), request.getValue().timeout().orElseThrow());
        assertEquals("VyatsuScheduleApi-Lab6/1.0", request.getValue().headers().firstValue("User-Agent").orElseThrow());
    }

    @Test
    void acceptsResponseWithPdfSignature() throws Exception {
        byte[] pdf = "%PDF-1.7".getBytes(StandardCharsets.US_ASCII);
        TrackedStream stream = new TrackedStream(pdf);
        HttpClient client = respondingWith(200, stream);

        assertArrayEquals(pdf, downloaderWith(client).downloadPdf(period(VALID_URL)));
        assertTrue(stream.closed);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "%PDF", "XPDF-", "%XDF-", "%PXF-", "%PDX-", "%PDF+"})
    void rejectsInvalidPdfSignature(String content) throws Exception {
        TrackedStream stream = new TrackedStream(content.getBytes(StandardCharsets.US_ASCII));
        VyatsuDownloader downloader = downloaderWith(respondingWith(200, stream));

        IOException error = assertThrows(IOException.class, () -> downloader.downloadPdf(period(VALID_URL)));

        assertEquals("Сервер вернул не PDF", error.getMessage());
        assertTrue(stream.closed);
    }

    @ParameterizedTest
    @ValueSource(ints = {302, 404, 503})
    void rejectsUnsuccessfulHttpStatus(int code) throws Exception {
        TrackedStream stream = new TrackedStream(new byte[0]);
        VyatsuDownloader downloader = downloaderWith(respondingWith(code, stream));

        IOException error = assertThrows(IOException.class, downloader::downloadCatalog);

        assertTrue(error.getMessage().startsWith("HTTP " + code + ":"));
        assertTrue(stream.closed);
    }

    @Test
    void rejectsResponseLargerThanTwentyMegabytes() throws Exception {
        TrackedStream stream = new TrackedStream(new byte[20 * 1024 * 1024 + 1]);
        VyatsuDownloader downloader = downloaderWith(respondingWith(200, stream));

        IOException error = assertThrows(IOException.class, downloader::downloadCatalog);

        assertEquals("Документ превышает 20 МБ", error.getMessage());
        assertTrue(stream.closed);
    }

    @Test
    void propagatesNetworkException() throws Exception {
        HttpClient client = mock(HttpClient.class);
        IOException failure = new IOException("Сбой соединения");
        when(client.<InputStream>send(any(HttpRequest.class), any())).thenThrow(failure);

        VyatsuDownloader downloader = downloaderWith(client);

        assertSame(failure, assertThrows(IOException.class, downloader::downloadCatalog));
    }
}
