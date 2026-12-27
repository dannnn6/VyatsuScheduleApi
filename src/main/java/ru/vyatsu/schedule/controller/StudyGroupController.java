package ru.vyatsu.schedule.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class StudyGroupController {

    private final StudyGroupService service;
    private final LessonService lessonService;

    @GetMapping
    public List<StudyGroupDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public StudyGroupDto findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-name")
    public List<StudyGroupDto> findByName(@RequestParam("name") String name) {
        return service.findByName(name);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudyGroupDto create(@Valid @RequestBody StudyGroupRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public StudyGroupDto update(
        @PathVariable("id") Long id, @Valid @RequestBody StudyGroupRequest request
    ) {
        return service.update(id, request);
    }

    @PutMapping("/by-name")
    public StudyGroupDto updateByName(
        @RequestParam("name") String name, @Valid @RequestBody StudyGroupRequest request
    ) {
        return service.updateByName(name, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }

    @DeleteMapping("/by-name")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByName(@RequestParam("name") String name) {
        service.deleteByName(name);
    }

    @GetMapping("/{id}/schedule")
    public List<LessonDto> findSchedule(
        @PathVariable("id") Long id,
        @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return lessonService.findByGroup(id, start, end);
    }
}
