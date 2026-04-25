package com.example.workouttracker.dto;

import com.example.workouttracker.model.WorkoutStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record WorkoutStatusUpdateRequest(
        @Schema(example = "COMPLETED")
        @NotNull(message = "Status is required")
        WorkoutStatus status,

        @Schema(example = "Completed all sets with good form")
        String notes,

        @Schema(example = "2026-04-27T20:00:00")
        LocalDateTime completedAt
) {
}
