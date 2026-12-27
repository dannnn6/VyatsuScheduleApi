package ru.vyatsu.schedule.parser;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;

public class VyatsuDownloader {

    private static final int MAX_BYTES = 20 * 1024 * 1024;
    private static final Set<String> PDF_HOSTS = Set.of(
        "old.vyatsu.ru", "www.vyatsu.ru", "vyatsu.ru"
    );

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NEVER)
        .build();

    public byte[] downloadCatalog() throws IOException, InterruptedException {
        return download(URI.create(GroupCatalogParser.CATALOG_URL));
    }

    public byte[] downloadPdf(PublishedPeriod period) throws IOException, InterruptedException {
        URI uri = URI.create(period.url());
        if (!"https".equals(uri.getScheme())
            || uri.getHost() == null || !PDF_HOSTS.contains(uri.getHost())
            || uri.getUserInfo() != null || uri.getPort() != -1
            || !uri.getPath().matches("(?i)/reports/schedule/Group/[0-9]{1,20}_[12]_[0-9]{8}_[0-9]{8}[.]pdf")) {
            throw new IOException("Недопустимый адрес PDF");
        }

        byte[] data = download(uri);
        if (data.length < 5 || data[0] != '%' || data[1] != 'P'
            || data[2] != 'D' || data[3] != 'F' || data[4] != '-') {
            throw new IOException("Сервер вернул не PDF");
        }
        return data;
    }

    private byte[] download(URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri)
            .timeout(Duration.ofSeconds(60))
            .header("User-Agent", "VyatsuScheduleApi-Lab6/1.0")
            .GET()
            .build();

        HttpResponse<InputStream> response = client.send(
            request, HttpResponse.BodyHandlers.ofInputStream()
        );

        try (InputStream stream = response.body()) {
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode() + ": " + uri);
            }

            byte[] data = stream.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) {
                throw new IOException("Документ превышает 20 МБ");
            }
            return data;
        }
    }
}
