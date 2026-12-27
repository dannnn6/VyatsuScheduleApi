package ru.vyatsu.schedule.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "study_groups")
@Getter
@Setter
@NoArgsConstructor
public class StudyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", unique = true, length = 20)
    private String externalId;

    @Column(nullable = false, length = 100)
    private String name;

    @ManyToMany(mappedBy = "groups")
    private Set<Lesson> lessons = new HashSet<>();
}