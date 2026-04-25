package com.example.workouttracker.dto;

public record ExerciseResponse(
        Long id,
        String name,
        String description,
        String category,
        String muscleGroup
) {
}
