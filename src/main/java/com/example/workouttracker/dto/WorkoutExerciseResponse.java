package com.example.workouttracker.dto;

import java.math.BigDecimal;

public record WorkoutExerciseResponse(
        Long id,
        Long exerciseId,
        String exerciseName,
        String category,
        String muscleGroup,
        Integer order,
        Integer sets,
        Integer reps,
        BigDecimal weight,
        String notes
) {
}
