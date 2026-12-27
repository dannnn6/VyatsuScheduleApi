package ru.vyatsu.schedule.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.service.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService service;
    private final LessonService lessonService;

    @GetMapping
    public List<TeacherDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TeacherDto findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-surname")
    public List<TeacherDto> findBySurname(@RequestParam("surname") String surname) {
        return service.findBySurname(surname);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherDto create(@Valid @RequestBody TeacherRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public TeacherDto update(
        @PathVariable("id") Long id, @Valid @RequestBody TeacherRequest request
    ) {
        return service.update(id, request);
    }

    @PutMapping("/by-surname")
    public TeacherDto updateBySurname(
        @RequestParam("surname") String surname, @Valid @RequestBody TeacherRequest request
    ) {
        return service.updateBySurname(surname, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }

    @DeleteMapping("/by-surname")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBySurname(@RequestParam("surname") String surname) {
        service.deleteBySurname(surname);
    }

    @GetMapping("/{id}/lessons")
    public List<LessonDto> findLessons(@PathVariable("id") Long id) {
        return lessonService.findByTeacher(id);
    }
}
