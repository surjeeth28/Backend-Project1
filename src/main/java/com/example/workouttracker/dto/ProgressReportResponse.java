package com.example.workouttracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProgressReportResponse(
        LocalDateTime from,
        LocalDateTime to,
        long totalWorkouts,
        long completedWorkouts,
        BigDecimal totalVolume,
        List<ExerciseProgressResponse> exerciseProgress
) {
}
