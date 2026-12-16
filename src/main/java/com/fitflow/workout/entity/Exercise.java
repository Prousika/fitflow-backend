package com.fitflow.workout.entity;

import com.fitflow.common.entity.BaseEntity;
import com.fitflow.workout.enums.DifficultyLevel;
import com.fitflow.workout.enums.MuscleGroup;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercise")
@Getter
@Setter
@NoArgsConstructor
public class Exercise extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String exerciseName;

    @Enumerated(EnumType.STRING)
    @Column(name = "muscle_group", length = 50)
    private MuscleGroup muscleGroup;

    @Column(length = 50)
    private String equipment;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private DifficultyLevel difficulty;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
