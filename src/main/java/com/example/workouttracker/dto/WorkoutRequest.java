package com.example.workouttracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record WorkoutRequest(
        @Schema(example = "Push Day")
        @NotBlank(message = "Title is required")
        String title,

        @Schema(example = "Increase bench press weight")
        String notes,

        @Schema(example = "2026-04-27T18:30:00")
        @NotNull(message = "Scheduled date/time is required")
        @FutureOrPresent(message = "Scheduled date/time must be in the present or future")
        LocalDateTime scheduledAt,

        @NotEmpty(message = "At least one exercise is required")
        List<@Valid WorkoutExerciseRequest> items
) {
}
