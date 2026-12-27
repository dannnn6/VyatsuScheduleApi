package ru.vyatsu.schedule.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// тут короче ФИО уникальное должно быть (ну то есть Фамилия + И. О.)

@Entity
@Table(
        name = "teachers",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"surname", "initials"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String surname;

    @Column(nullable = false, length = 10)
    private String initials;

    @OneToMany(mappedBy = "teacher")
    private List<Lesson> lessons = new ArrayList<>();
}