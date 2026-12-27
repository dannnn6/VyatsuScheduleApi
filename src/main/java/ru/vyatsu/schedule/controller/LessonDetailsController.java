package ru.vyatsu.schedule.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.service.*;

import java.util.List;

@RestController
@RequestMapping("/api/details")
@RequiredArgsConstructor
public class LessonDetailsController {

    private final LessonDetailsService service;

    @GetMapping
    public List<LessonDetailsDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LessonDetailsDto findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-room")
    public List<LessonDetailsDto> findByRoom(@RequestParam("room") String room) {
        return service.findByRoom(room);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonDetailsDto create(@Valid @RequestBody LessonDetailsRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public LessonDetailsDto update(
        @PathVariable("id") Long id, @Valid @RequestBody LessonDetailsRequest request
    ) {
        return service.update(id, request);
    }

    @PutMapping("/by-room")
    public LessonDetailsDto updateByRoom(
        @RequestParam("room") String room, @Valid @RequestBody LessonDetailsRequest request
    ) {
        return service.updateByRoom(room, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }

    @DeleteMapping("/by-room")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByRoom(@RequestParam("room") String room) {
        service.deleteByRoom(room);
    }
}
