package com.example.workouttracker.service;

import com.example.workouttracker.dto.ExerciseResponse;
import com.example.workouttracker.repository.ExerciseRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    public List<ExerciseResponse> findAll() {
        return exerciseRepository.findAll()
                .stream()
                .map(exercise -> new ExerciseResponse(
                        exercise.getId(),
                        exercise.getName(),
                        exercise.getDescription(),
                        exercise.getCategory(),
                        exercise.getMuscleGroup()
                ))
                .toList();
    }
}
