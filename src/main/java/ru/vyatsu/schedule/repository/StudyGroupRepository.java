package ru.vyatsu.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vyatsu.schedule.model.StudyGroup;

import java.util.List;
import java.util.Optional;

public interface StudyGroupRepository
        extends JpaRepository<StudyGroup, Long> {

    Optional<StudyGroup> findByExternalId(String externalId);

    List<StudyGroup> findByNameIgnoreCase(String name);
}