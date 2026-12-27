package ru.vyatsu.schedule.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "lesson_details")
@Getter
@Setter
@NoArgsConstructor
public class LessonDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String room;

    @Column(length = 10)
    private String subgroup;

    @Column(length = 500)
    private String note;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "lesson_id",
            nullable = false,
            unique = true
    )
    private Lesson lesson;
}