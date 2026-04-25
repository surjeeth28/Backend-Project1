package com.example.workouttracker.dto;

import com.example.workouttracker.model.WorkoutStatus;
import java.time.LocalDateTime;
import java.util.List;

public record WorkoutResponse(
        Long id,
        String title,
        String notes,
        WorkoutStatus status,
        LocalDateTime scheduledAt,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<WorkoutExerciseResponse> items
) {
}
