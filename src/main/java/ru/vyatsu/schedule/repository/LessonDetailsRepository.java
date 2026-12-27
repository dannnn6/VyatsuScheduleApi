package ru.vyatsu.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vyatsu.schedule.model.LessonDetails;

import java.util.List;
import java.util.Optional;

public interface LessonDetailsRepository
        extends JpaRepository<LessonDetails, Long> {

    Optional<LessonDetails> findByLesson_Id(Long lessonId);

    List<LessonDetails> findByRoomIgnoreCase(String room);
}