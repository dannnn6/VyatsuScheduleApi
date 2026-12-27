package ru.vyatsu.schedule.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import ru.vyatsu.schedule.dto.GroupImportResult;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.parser.*;
import ru.vyatsu.schedule.service.ScheduleImportService;
import ru.vyatsu.schedule.service.ScheduleParserService;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ParserImportControllerTest {

    private static final String ID = "26248";
    private static final String GROUP = "ФИб-3301-51-00";
    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate END = LocalDate.of(2026, 12, 20);

    @Mock private ScheduleParserService parser;
    @Mock private ScheduleImportService importer;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new ScheduleParserController(parser), new ScheduleImportController(importer))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    }

    private PublishedPeriod period() {
        return new PublishedPeriod(1, START, END,
            "https://old.vyatsu.ru/reports/schedule/Group/26248_1_07122026_20122026.pdf");
    }

    private ScheduleImportResult imported() {
        return new ScheduleImportResult(1L, ID, GROUP, START, END, 1, true, false,
            1, 0, 1, 1, 0, 0, 0, 0, 0);
    }

    @Test
    void getsCatalogWithNameFilterWithoutImport() throws Exception {
        when(parser.findGroups("ФИб")).thenReturn(new GroupCatalog(
            List.of(new CatalogGroup(ID, GROUP, List.of(period()))), List.of()));
        mvc.perform(get("/api/parser/groups").param("name", "ФИб"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.groups", hasSize(1)))
            .andExpect(jsonPath("$.groups[0].externalId").value(ID));
        verifyNoInteractions(importer);
    }

    @Test
    void previewsScheduleWithParsedDatesAndSemester() throws Exception {
        when(parser.parseSchedule(ID, START, END, 1)).thenReturn(
            new ParsedSchedule(ID, GROUP, period(), 0, List.of(), List.of()));
        mvc.perform(get("/api/parser/schedule").param("externalId", ID)
                .param("start", START.toString()).param("end", END.toString()).param("semester", "1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.externalId").value(ID));
        verify(parser).parseSchedule(ID, START, END, 1);
        verifyNoInteractions(importer);
    }

    @Test
    void importsGroupsViaPost() throws Exception {
        when(importer.importGroups()).thenReturn(new GroupImportResult(2, 1, 0, 1));
        mvc.perform(post("/api/import/groups")).andExpect(status().isOk())
            .andExpect(jsonPath("$.groupsFound").value(2))
            .andExpect(jsonPath("$.groupsCreated").value(1));
    }

    @Test
    void importsLatestPeriodWithDefaultReplacementFlag() throws Exception {
        when(importer.importSchedule(ID, null, null, null, false)).thenReturn(imported());
        mvc.perform(post("/api/import/schedule").param("externalId", ID))
            .andExpect(status().isOk()).andExpect(jsonPath("$.lessonsCreated").value(1));
        verify(importer).importSchedule(ID, null, null, null, false);
    }

    @Test
    void forwardsExplicitReplaceMissingParameter() throws Exception {
        when(importer.importSchedule(ID, START, END, 1, true)).thenReturn(imported());
        mvc.perform(post("/api/import/schedule").param("externalId", ID)
                .param("start", START.toString()).param("end", END.toString())
                .param("semester", "1").param("replaceMissing", "true"))
            .andExpect(status().isOk());
        verify(importer).importSchedule(ID, START, END, 1, true);
    }

    @Test
    void missingAndMalformedParametersReturn400() throws Exception {
        mvc.perform(get("/api/parser/schedule")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/import/schedule").param("externalId", ID).param("start", "не дата"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(parser, importer);
    }

    @Test
    void siteFailureReturns502() throws Exception {
        when(parser.findGroups(null)).thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Сайт недоступен"));
        mvc.perform(get("/api/parser/groups")).andExpect(status().isBadGateway());
    }

    @Test
    void constraintViolationReturns409AndMessage() throws Exception {
        when(importer.importGroups()).thenThrow(new DataIntegrityViolationException("test"));
        mvc.perform(post("/api/import/groups")).andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Нарушено ограничение целостности базы данных"));
    }
}
