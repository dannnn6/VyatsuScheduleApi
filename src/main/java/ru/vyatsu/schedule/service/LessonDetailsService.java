package ru.vyatsu.schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.*;
import ru.vyatsu.schedule.repository.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LessonDetailsService {

    private final LessonDetailsRepository repository;
    private final LessonRepository lessonRepository;

    public List<LessonDetailsDto> findAll() {
        return repository.findAll().stream()
            .map(DtoMapper::toDto).toList();
    }

    public LessonDetailsDto findById(Long id) {
        return DtoMapper.toDto(getDetails(id));
    }

    public List<LessonDetailsDto> findByRoom(String room) {
        return repository.findByRoomIgnoreCase(room.strip()).stream()
            .map(DtoMapper::toDto).toList();
    }

    public LessonDetailsDto create(LessonDetailsRequest request) {
        Lesson lesson = lessonRepository.findById(request.lessonId())
            .orElseThrow(() -> ApiChecks.notFound("Занятие не найдено"));

        if (lesson.getDetails() != null) {
            throw ApiChecks.conflict("У занятия уже есть дополнительные сведения");
        }

        LessonDetails details = new LessonDetails();
        lesson.setDetails(details);
        updateFields(details, request);

        return DtoMapper.toDto(repository.save(details));
    }

    public LessonDetailsDto update(Long id, LessonDetailsRequest request) {
        return updateDetails(getDetails(id), request);
    }

    public LessonDetailsDto updateByRoom(String room, LessonDetailsRequest request) {
        return updateDetails(ApiChecks.single(
            repository.findByRoomIgnoreCase(room.strip())
        ), request);
    }

    public void delete(Long id) {
        deleteDetails(getDetails(id));
    }

    public void deleteByRoom(String room) {
        deleteDetails(ApiChecks.single(
            repository.findByRoomIgnoreCase(room.strip())
        ));
    }

    private LessonDetails getDetails(Long id) {
        return repository.findById(id).orElseThrow(
            () -> ApiChecks.notFound("Дополнительные сведения не найдены")
        );
    }

    private LessonDetailsDto updateDetails(
        LessonDetails details, LessonDetailsRequest request
    ) {
        if (!details.getLesson().getId().equals(request.lessonId())) {
            throw ApiChecks.conflict("Нельзя перенести сведения на другое занятие");
        }

        updateFields(details, request);
        return DtoMapper.toDto(repository.save(details));
    }

    private void updateFields(LessonDetails details, LessonDetailsRequest request) {
        details.setRoom(ApiChecks.optionalText(request.room()));
        details.setSubgroup(ApiChecks.optionalText(request.subgroup()));
        details.setNote(ApiChecks.optionalText(request.note()));
    }

    private void deleteDetails(LessonDetails details) {
        // orphanRemoval = true удалит отсоединённую запись LessonDetails.
        details.getLesson().setDetails(null);
    }
}
