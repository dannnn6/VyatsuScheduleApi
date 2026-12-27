package ru.vyatsu.schedule.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ru.vyatsu.schedule.parser.GroupCatalog;
import ru.vyatsu.schedule.parser.ParsedSchedule;
import ru.vyatsu.schedule.service.ScheduleParserService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/parser")
public class ScheduleParserController {

    private final ScheduleParserService service;

    public ScheduleParserController(ScheduleParserService service) {
        this.service = service;
    }

    @GetMapping("/groups")
    public GroupCatalog findGroups(
        @RequestParam(name = "name", required = false) String name
    ) {
        return service.findGroups(name);
    }

    @GetMapping("/schedule")
    public ParsedSchedule parseSchedule(
        @RequestParam("externalId") String externalId,
        @RequestParam(value = "start", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam(value = "end", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
        @RequestParam(value = "semester", required = false) Integer semester
    ) {
        return service.parseSchedule(externalId, start, end, semester);
    }
}
