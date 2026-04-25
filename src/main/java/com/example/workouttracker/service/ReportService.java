package com.example.workouttracker.service;

import com.example.workouttracker.dto.ExerciseProgressResponse;
import com.example.workouttracker.dto.ProgressReportResponse;
import com.example.workouttracker.model.UserAccount;
import com.example.workouttracker.model.Workout;
import com.example.workouttracker.model.WorkoutExercise;
import com.example.workouttracker.model.WorkoutStatus;
import com.example.workouttracker.repository.WorkoutRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final WorkoutRepository workoutRepository;

    public ReportService(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @Transactional(readOnly = true)
    public ProgressReportResponse generate(UserAccount user, LocalDateTime from, LocalDateTime to) {
        List<Workout> workouts = workoutRepository.findByUserAndScheduledAtBetweenOrderByScheduledAtAsc(user, from, to);
        List<Workout> completed = workouts.stream()
                .filter(workout -> workout.getStatus() == WorkoutStatus.COMPLETED)
                .toList();

        Map<String, Summary> summaryByExercise = new LinkedHashMap<>();
        BigDecimal totalVolume = BigDecimal.ZERO;

        for (Workout workout : completed) {
            for (WorkoutExercise item : workout.getItems()) {
                Summary summary = summaryByExercise.computeIfAbsent(
                        item.getExercise().getName(),
                        ignored -> new Summary()
                );

                summary.totalSets += item.getSetsCount();
                summary.totalReps += (long) item.getSetsCount() * item.getRepsCount();
                BigDecimal weight = item.getWeight() == null ? BigDecimal.ZERO : item.getWeight();
                summary.maxWeight = summary.maxWeight.max(weight);
                BigDecimal itemVolume = weight.multiply(BigDecimal.valueOf(item.getSetsCount() * (long) item.getRepsCount()));
                summary.totalVolume = summary.totalVolume.add(itemVolume);
                totalVolume = totalVolume.add(itemVolume);
            }
        }

        List<ExerciseProgressResponse> exercises = summaryByExercise.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(Comparator.naturalOrder()))
                .map(entry -> new ExerciseProgressResponse(
                        entry.getKey(),
                        entry.getValue().totalSets,
                        entry.getValue().totalReps,
                        entry.getValue().maxWeight,
                        entry.getValue().totalVolume
                ))
                .toList();

        return new ProgressReportResponse(
                from,
                to,
                workouts.size(),
                completed.size(),
                totalVolume,
                exercises
        );
    }

    private static class Summary {
        private long totalSets = 0L;
        private long totalReps = 0L;
        private BigDecimal maxWeight = BigDecimal.ZERO;
        private BigDecimal totalVolume = BigDecimal.ZERO;
    }
}
