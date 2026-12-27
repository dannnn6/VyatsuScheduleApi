package ru.vyatsu.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vyatsu.schedule.model.Teacher;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository
        extends JpaRepository<Teacher, Long> {

    List<Teacher> findBySurnameIgnoreCase(String surname);

    Optional<Teacher> findBySurnameAndInitials(
            String surname,
            String initials
    );
}