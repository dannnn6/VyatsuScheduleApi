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
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService service;

    @GetMapping
    public List<LessonDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LessonDto findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-title")
    public List<LessonDto> findByTitle(@RequestParam("title") String title) {
        return service.findByTitle(title);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonDto create(@Valid @RequestBody LessonRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public LessonDto update(
        @PathVariable("id") Long id, @Valid @RequestBody LessonRequest request
    ) {
        return service.update(id, request);
    }

    @PutMapping("/by-title")
    public LessonDto updateByTitle(
        @RequestParam("title") String title, @Valid @RequestBody LessonRequest request
    ) {
        return service.updateByTitle(title, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }

    @DeleteMapping("/by-title")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByTitle(@RequestParam("title") String title) {
        service.deleteByTitle(title);
    }

    @GetMapping("/by-date")
    public List<LessonDto> findByDate(
        @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return service.findByDate(date);
    }

    @GetMapping("/{id}/groups")
    public List<StudyGroupDto> findGroups(@PathVariable("id") Long id) {
        return service.findGroups(id);
    }

    @GetMapping("/{id}/details")
    public LessonDetailsDto findDetails(@PathVariable("id") Long id) {
        return service.findDetails(id);
    }
}
