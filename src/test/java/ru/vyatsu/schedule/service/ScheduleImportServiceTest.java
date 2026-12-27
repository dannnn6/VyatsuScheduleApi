package ru.vyatsu.schedule.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.dto.GroupImportResult;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.parser.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleImportServiceTest {

    private static final String ID = "26248";
    private static final String NAME = "ФИб-3301-51-00";
    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate END = LocalDate.of(2026, 12, 20);
    private static final PublishedPeriod PERIOD = new PublishedPeriod(1, START, END, "https://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf");

    @Mock private ScheduleParserService parser;
    @Mock private ScheduleImportWriter writer;
    private ScheduleImportService service;

    @BeforeEach
    void setUp() {
        service = new ScheduleImportService(parser, writer);
    }

    private ParsedSchedule parsed() {
        return new ParsedSchedule(ID, NAME, PERIOD, 0, List.of(), List.of());
    }

    @Test
    void importsCatalogThroughWriter() {
        GroupCatalog catalog = new GroupCatalog(List.of(new CatalogGroup(ID, NAME, List.of(PERIOD))), List.of());
        GroupImportResult expected = new GroupImportResult(1, 1, 0, 0);
        when(parser.getCatalog()).thenReturn(catalog);
        when(writer.saveGroups(catalog)).thenReturn(expected);
        assertSame(expected, service.importGroups());
        verify(writer).saveGroups(catalog);
    }

    @Test
    void rejectsInvalidExternalIdBeforeParsing() {
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.importSchedule("invalid", START, END, 1, false)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.importSchedule(null, START, END, 1, false)).getStatusCode());
        verifyNoInteractions(parser, writer);
    }

    @Test
    void forwardsScheduleAndReplacementFlagToWriter() {
        ParsedSchedule schedule = parsed();
        PublishedPeriod later = new PublishedPeriod(1, END.plusDays(1), END.plusDays(7), "later.pdf");
        when(parser.parseSchedule(ID, START, END, 1)).thenReturn(schedule);
        when(parser.getCatalog()).thenReturn(new GroupCatalog(
            List.of(new CatalogGroup(ID, NAME, List.of(PERIOD, later))), List.of()));
        ScheduleImportResult expected = new ScheduleImportResult(
            1L, ID, NAME, START, END, 1, true, false,
            1, 0, 1, 1, 0, 0, 0, 0, 0);
        when(writer.saveSchedule(schedule, true)).thenReturn(expected);

        assertSame(expected, service.importSchedule(ID, START, END, 1, true));
        verify(writer).saveSchedule(schedule, true);
    }

    @Test
    void overlappingPublicationsAreRejectedBeforeDatabaseWrite() {
        when(parser.parseSchedule(ID, START, END, 1)).thenReturn(parsed());
        PublishedPeriod overlap = new PublishedPeriod(1, END.minusDays(1), END.plusDays(7), "overlap.pdf");
        when(parser.getCatalog()).thenReturn(new GroupCatalog(
            List.of(new CatalogGroup(ID, NAME, List.of(PERIOD, overlap))), List.of()));
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> service.importSchedule(ID, START, END, 1, false)).getStatusCode());
        verifyNoInteractions(writer);
    }

    @Test
    void parserFailureDoesNotReachDatabaseWriter() {
        ResponseStatusException error = new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Сайт недоступен");
        when(parser.parseSchedule(ID, START, END, 1)).thenThrow(error);
        assertSame(error, assertThrows(ResponseStatusException.class,
            () -> service.importSchedule(ID, START, END, 1, false)));
        verifyNoInteractions(writer);
    }

    @Test
    void missingGroupAfterCatalogUpdateIsRejected() {
        when(parser.parseSchedule(ID, START, END, 1)).thenReturn(parsed());
        when(parser.getCatalog()).thenReturn(new GroupCatalog(List.of(), List.of()));
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> service.importSchedule(ID, START, END, 1, false)).getStatusCode());
        verifyNoInteractions(writer);
    }
}
