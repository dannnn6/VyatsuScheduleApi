package ru.vyatsu.schedule.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.vyatsu.schedule.dto.GroupImportResult;
import ru.vyatsu.schedule.dto.ScheduleImportResult;
import ru.vyatsu.schedule.service.ScheduleImportService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/import")
public class ScheduleImportController {

    private final ScheduleImportService service;

    public ScheduleImportController(ScheduleImportService service) {
        this.service = service;
    }

    @PostMapping("/groups")
    public GroupImportResult importGroups() {
        return service.importGroups();
    }

    @PostMapping("/schedule")
    public ScheduleImportResult importSchedule(
        @RequestParam("externalId") String externalId,
        @RequestParam(value = "start", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam(value = "end", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
        @RequestParam(value = "semester", required = false) Integer semester,
        @RequestParam(value = "replaceMissing", defaultValue = "false") boolean replaceMissing
    ) {
        return service.importSchedule(externalId, start, end, semester, replaceMissing);
    }
}
