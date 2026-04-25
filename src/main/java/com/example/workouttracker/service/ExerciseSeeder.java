package com.example.workouttracker.service;

import com.example.workouttracker.model.Exercise;
import com.example.workouttracker.repository.ExerciseRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ExerciseSeeder implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;

    public ExerciseSeeder(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    @Override
    public void run(String... args) {
        if (exerciseRepository.count() > 0) {
            return;
        }

        exerciseRepository.saveAll(List.of(
                new Exercise("Bench Press", "Compound chest press using a barbell or machine.", "strength", "chest"),
                new Exercise("Incline Dumbbell Press", "Upper chest focused dumbbell press.", "strength", "chest"),
                new Exercise("Pull Up", "Bodyweight vertical pulling movement.", "strength", "back"),
                new Exercise("Bent Over Row", "Horizontal pulling movement for the back.", "strength", "back"),
                new Exercise("Squat", "Compound lower body movement targeting legs and glutes.", "strength", "legs"),
                new Exercise("Romanian Deadlift", "Hip hinge movement focusing on hamstrings and glutes.", "strength", "legs"),
                new Exercise("Shoulder Press", "Overhead pressing movement for shoulders.", "strength", "shoulders"),
                new Exercise("Bicep Curl", "Isolation exercise for biceps.", "strength", "arms"),
                new Exercise("Running", "Steady-state or interval-based cardiovascular exercise.", "cardio", "full body"),
                new Exercise("Hamstring Stretch", "Flexibility exercise to improve posterior chain mobility.", "flexibility", "legs")
        ));
    }
}
