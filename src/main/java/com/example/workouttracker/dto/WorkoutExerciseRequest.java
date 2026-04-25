package com.example.workouttracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record WorkoutExerciseRequest(
        @Schema(example = "1")
        @NotNull(message = "Exercise id is required")
        Long exerciseId,

        @Schema(example = "4")
        @NotNull(message = "Sets are required")
        @Min(value = 1, message = "Sets must be at least 1")
        Integer sets,

        @Schema(example = "8")
        @NotNull(message = "Reps are required")
        @Min(value = 1, message = "Reps must be at least 1")
        Integer reps,

        @Schema(example = "60.0")
        @DecimalMin(value = "0.0", inclusive = true, message = "Weight cannot be negative")
        BigDecimal weight,

        @Schema(example = "Controlled tempo")
        String notes
) {
}
