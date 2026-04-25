package com.example.workouttracker.dto;

import java.math.BigDecimal;

public record ExerciseProgressResponse(
        String exerciseName,
        long totalSets,
        long totalReps,
        BigDecimal maxWeight,
        BigDecimal totalVolume
) {
}
