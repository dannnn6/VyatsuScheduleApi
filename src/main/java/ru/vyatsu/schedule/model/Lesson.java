package ru.vyatsu.schedule.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lessons")
@Getter
@Setter
@NoArgsConstructor
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "lesson_type", length = 50)
    private String lessonType;

    @Column(name = "lesson_date", nullable = false)
    private LocalDate lessonDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(nullable = false)
    private boolean imported;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @ManyToMany
    @JoinTable(
            name = "lesson_groups",
            joinColumns = @JoinColumn(name = "lesson_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private Set<StudyGroup> groups = new HashSet<>();

    @OneToOne(
            mappedBy = "lesson",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private LessonDetails details;

    // add и remove изменяют ОБЕ СТОРОНЫ СВЯЗИ
    public void addGroup(StudyGroup group) {
        groups.add(group);
        group.getLessons().add(this);
    }

    public void removeGroup(StudyGroup group) {
        groups.remove(group);
        group.getLessons().remove(this);
    }

    public void setDetails(LessonDetails details) {
        if (this.details != null && this.details != details) {
            this.details.setLesson(null);
        }

        this.details = details;

        if (details != null) {
            details.setLesson(this);
        }
    }
}