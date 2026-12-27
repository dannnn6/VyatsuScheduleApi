package ru.vyatsu.schedule.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.parser.*;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;
import java.util.List;

@Service
public class ScheduleParserService {

    private final VyatsuDownloader downloader = new VyatsuDownloader();
    private final GroupCatalogParser catalogParser = new GroupCatalogParser();
    private final PdfScheduleParser pdfParser = new PdfScheduleParser();

    private GroupCatalog cachedCatalog;
    private Instant cachedAt = Instant.EPOCH;

    // Не скачиваем HTML-каталог заново для каждой группы.
    public synchronized GroupCatalog getCatalog() {
        if (cachedCatalog == null || cachedAt.plus(Duration.ofMinutes(5)).isBefore(Instant.now())) {
            try {
                cachedCatalog = catalogParser.parse(downloader.downloadCatalog());
                cachedAt = Instant.now();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Загрузка прервана", ex);
            } catch (IOException ex) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Не удалось получить каталог ВятГУ", ex
                );
            }
        }

        return cachedCatalog;
    }

    public GroupCatalog findGroups(String name) {
        GroupCatalog catalog = getCatalog();
        if (name == null || name.isBlank()) {
            return catalog;
        }

        String filter = name.strip().toLowerCase(Locale.ROOT);

        return new GroupCatalog(
            catalog.groups().stream()
                .filter(group -> group.name().toLowerCase(Locale.ROOT).contains(filter))
                .toList(),
            catalog.issues()
        );
    }

    public ParsedSchedule parseSchedule(String externalId, LocalDate start, LocalDate end, Integer semester) {
        if ((start == null) != (end == null) || (start != null && start.isAfter(end))) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Укажите корректные начало и конец периода"
            );
        }

        if (semester != null && semester != 1 && semester != 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Семестр должен быть 1 или 2");
        }

        CatalogGroup group = getCatalog().groups().stream()
            .filter(g -> g.externalId().equals(externalId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Группа не найдена в каталоге ВятГУ"
            ));

        List<PublishedPeriod> candidates = group.periods().stream()
            .filter(p -> semester == null || p.semester() == semester)
            .filter(p -> start == null || (p.start().equals(start) && p.end().equals(end)))
            .toList();

        if (candidates.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "PDF за этот период не опубликован");
        }

        if (start == null) {
            PublishedPeriod latest = candidates.stream()
                .max(Comparator.comparing(PublishedPeriod::start)
                    .thenComparing(PublishedPeriod::end))
                .orElseThrow();
            candidates = candidates.stream()
                .filter(p -> p.start().equals(latest.start()) && p.end().equals(latest.end()))
                .toList();
        }

        if (candidates.size() > 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Период опубликован для двух семестров. Укажите semester=1 или semester=2"
            );
        }

        PublishedPeriod period = candidates.get(0);

        try {
            return pdfParser.parse(downloader.downloadPdf(period), group, period);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Загрузка прервана", ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Не удалось скачать или разобрать PDF ВятГУ", ex
            );
        }
    }
}
