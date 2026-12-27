package ru.vyatsu.schedule.service;

import org.springframework.stereotype.Service;
import ru.vyatsu.schedule.dto.GroupImportResult;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.parser.CatalogGroup;
import ru.vyatsu.schedule.parser.ParsedSchedule;

import java.time.LocalDate;

@Service
public class ScheduleImportService {

    private final ScheduleParserService parserService;
    private final ScheduleImportWriter writer;

    public ScheduleImportService(ScheduleParserService parserService, ScheduleImportWriter writer) {
        this.parserService = parserService;
        this.writer = writer;
    }

    // Не запускаем два импорта одновременно в одном экземпляре приложения.
    public synchronized GroupImportResult importGroups() {
        return writer.saveGroups(parserService.getCatalog());
    }

    public synchronized ScheduleImportResult importSchedule(
        String externalId, LocalDate start, LocalDate end, Integer semester, boolean replaceMissing
    ) {
        if (externalId == null || !externalId.matches("[0-9]{1,20}")) {
            throw ApiChecks.badRequest("Некорректный внешний ID группы");
        }

        // HTTP-запрос и разбор PDF происходят до открытия транзакции БД.
        ParsedSchedule schedule = parserService.parseSchedule(externalId, start, end, semester);

        CatalogGroup group = parserService.getCatalog().groups().stream()
            .filter(g -> g.externalId().equals(externalId))
            .findFirst()
            .orElseThrow(() -> ApiChecks.notFound("Группа не найдена"));

        // В существующей схеме нет отдельного идентификатора исходного PDF.
        // Нельзя безопасно заменить наложившиеся периоды разных публикаций.
        boolean overlap = group.periods().stream().anyMatch(period ->
            !period.equals(schedule.period())
                && !period.end().isBefore(schedule.period().start())
                && !period.start().isAfter(schedule.period().end())
        );
        if (overlap) {
            throw ApiChecks.conflict("Пересекающиеся опубликованные периоды: импорт неоднозначен");
        }

        return writer.saveSchedule(schedule, replaceMissing);
    }
}
