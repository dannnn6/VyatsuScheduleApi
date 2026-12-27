package ru.vyatsu.schedule.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vyatsu.schedule.dto.*;
import ru.vyatsu.schedule.model.StudyGroup;
import ru.vyatsu.schedule.repository.LessonRepository;
import ru.vyatsu.schedule.repository.StudyGroupRepository;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class StudyGroupService {

    private final StudyGroupRepository repository;
    private final LessonRepository lessonRepository;

    public List<StudyGroupDto> findAll() {
        return repository.findAll().stream()
            .map(DtoMapper::toDto).toList();
    }

    public StudyGroupDto findById(Long id) {
        return DtoMapper.toDto(getGroup(id));
    }

    public List<StudyGroupDto> findByName(String name) {
        return repository.findByNameIgnoreCase(name.strip()).stream()
            .map(DtoMapper::toDto).toList();
    }

    public StudyGroupDto create(StudyGroupRequest request) {
        return save(new StudyGroup(), request);
    }

    public StudyGroupDto update(Long id, StudyGroupRequest request) {
        return save(getGroup(id), request);
    }

    public StudyGroupDto updateByName(String name, StudyGroupRequest request) {
        return save(ApiChecks.single(
            repository.findByNameIgnoreCase(name.strip())
        ), request);
    }

    public void delete(Long id) {
        deleteGroup(getGroup(id));
    }

    public void deleteByName(String name) {
        deleteGroup(ApiChecks.single(
            repository.findByNameIgnoreCase(name.strip())
        ));
    }

    private StudyGroup getGroup(Long id) {
        return repository.findById(id).orElseThrow(
            () -> ApiChecks.notFound("Группа не найдена")
        );
    }

    private StudyGroupDto save(StudyGroup group, StudyGroupRequest request) {
        if (request.externalId() != null) {
            repository.findByExternalId(request.externalId())
                .ifPresent(existing -> {
                    if (!Objects.equals(existing.getId(), group.getId())) {
                        throw ApiChecks.conflict("Такой внешний ID уже существует");
                    }
                });
        }

        group.setExternalId(request.externalId());
        group.setName(request.name().strip());
        return DtoMapper.toDto(repository.save(group));
    }

    private void deleteGroup(StudyGroup group) {
        if (lessonRepository.existsByGroups_Id(group.getId())) {
            throw ApiChecks.conflict("У группы есть занятия");
        }
        repository.delete(group);
    }
}
