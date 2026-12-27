package ru.vyatsu.schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.Teacher;
import ru.vyatsu.schedule.repository.LessonRepository;
import ru.vyatsu.schedule.repository.TeacherRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherService {

    private final TeacherRepository repository;
    private final LessonRepository lessonRepository;

    public List<TeacherDto> findAll() {
        return repository.findAll().stream()
            .map(DtoMapper::toDto).toList();
    }

    public TeacherDto findById(Long id) {
        return DtoMapper.toDto(getTeacher(id));
    }

    public List<TeacherDto> findBySurname(String surname) {
        return repository.findBySurnameIgnoreCase(surname.strip()).stream()
            .map(DtoMapper::toDto).toList();
    }

    public TeacherDto create(TeacherRequest request) {
        return save(new Teacher(), request);
    }

    public TeacherDto update(Long id, TeacherRequest request) {
        return save(getTeacher(id), request);
    }

    public TeacherDto updateBySurname(String surname, TeacherRequest request) {
        Teacher teacher = ApiChecks.single(
            repository.findBySurnameIgnoreCase(surname.strip())
        );
        return save(teacher, request);
    }

    public void delete(Long id) {
        deleteTeacher(getTeacher(id));
    }

    public void deleteBySurname(String surname) {
        deleteTeacher(ApiChecks.single(
            repository.findBySurnameIgnoreCase(surname.strip())
        ));
    }

    private Teacher getTeacher(Long id) {
        return repository.findById(id).orElseThrow(
            () -> ApiChecks.notFound("Преподаватель не найден")
        );
    }

    private TeacherDto save(Teacher teacher, TeacherRequest request) {
        String surname = request.surname().strip();
        String initials = request.initials().strip().toUpperCase(Locale.ROOT);

        repository.findBySurnameAndInitials(surname, initials)
            .ifPresent(existing -> {
                if (!Objects.equals(existing.getId(), teacher.getId())) {
                    throw ApiChecks.conflict("Такой преподаватель уже существует");
                }
            });

        teacher.setSurname(surname);
        teacher.setInitials(initials);
        return DtoMapper.toDto(repository.save(teacher));
    }

    private void deleteTeacher(Teacher teacher) {
        if (lessonRepository.existsByTeacher_Id(teacher.getId())) {
            throw ApiChecks.conflict("У преподавателя есть занятия");
        }
        repository.delete(teacher);
    }
}
