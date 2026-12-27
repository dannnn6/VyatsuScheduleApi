package ru.vyatsu.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vyatsu.schedule.model.Lesson;

import java.time.LocalDate;
import java.util.List;

public interface LessonRepository
        extends JpaRepository<Lesson, Long> {

    List<Lesson> findByTitleIgnoreCase(String title);

    List<Lesson> findByLessonDate(LocalDate date);

    List<Lesson> findByTeacher_Id(Long teacherId);

    List<Lesson>
    findDistinctByGroups_IdAndLessonDateBetweenOrderByLessonDateAscStartTimeAsc(
            Long groupId,
            LocalDate start,
            LocalDate end
    );

    boolean existsByTeacher_Id(Long teacherId);

    boolean existsByGroups_Id(Long groupId);
}

// сказать, что самым сложным было разобраться (работет то найс, но разобраться, чтобы было найс - не найс)