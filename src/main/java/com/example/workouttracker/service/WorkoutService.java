package com.example.workouttracker.service;

import com.example.workouttracker.dto.WorkoutExerciseRequest;
import com.example.workouttracker.dto.WorkoutExerciseResponse;
import com.example.workouttracker.dto.WorkoutRequest;
import com.example.workouttracker.dto.WorkoutResponse;
import com.example.workouttracker.dto.WorkoutStatusUpdateRequest;
import com.example.workouttracker.exception.ResourceNotFoundException;
import com.example.workouttracker.model.Exercise;
import com.example.workouttracker.model.UserAccount;
import com.example.workouttracker.model.Workout;
import com.example.workouttracker.model.WorkoutExercise;
import com.example.workouttracker.model.WorkoutStatus;
import com.example.workouttracker.repository.ExerciseRepository;
import com.example.workouttracker.repository.WorkoutRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public WorkoutService(WorkoutRepository workoutRepository, ExerciseRepository exerciseRepository) {
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Transactional
    public WorkoutResponse createWorkout(UserAccount user, WorkoutRequest request) {
        Workout workout = new Workout();
        workout.setUser(user);
        workout.setTitle(request.title());
        workout.setNotes(request.notes());
        workout.setScheduledAt(request.scheduledAt());
        workout.setStatus(WorkoutStatus.PLANNED);
        applyItems(workout, request.items());
        return toResponse(workoutRepository.save(workout));
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponse> listWorkouts(UserAccount user, WorkoutStatus status) {
        List<Workout> workouts = status == null
                ? workoutRepository.findByUserOrderByScheduledAtAsc(user)
                : workoutRepository.findByUserAndStatusOrderByScheduledAtAsc(user, status);
        return workouts.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WorkoutResponse getWorkout(UserAccount user, Long workoutId) {
        return toResponse(findOwnedWorkout(user, workoutId));
    }

    @Transactional
    public WorkoutResponse updateWorkout(UserAccount user, Long workoutId, WorkoutRequest request) {
        Workout workout = findOwnedWorkout(user, workoutId);
        workout.setTitle(request.title());
        workout.setNotes(request.notes());
        workout.setScheduledAt(request.scheduledAt());
        workout.clearItems();
        applyItems(workout, request.items());
        return toResponse(workoutRepository.save(workout));
    }

    @Transactional
    public WorkoutResponse updateStatus(UserAccount user, Long workoutId, WorkoutStatusUpdateRequest request) {
        Workout workout = findOwnedWorkout(user, workoutId);
        workout.setStatus(request.status());
        if (request.notes() != null && !request.notes().isBlank()) {
            workout.setNotes(request.notes());
        }

        if (request.status() == WorkoutStatus.COMPLETED) {
            workout.setCompletedAt(request.completedAt() != null ? request.completedAt() : LocalDateTime.now());
        } else {
            workout.setCompletedAt(null);
        }

        return toResponse(workoutRepository.save(workout));
    }

    @Transactional
    public void deleteWorkout(UserAccount user, Long workoutId) {
        Workout workout = findOwnedWorkout(user, workoutId);
        workoutRepository.delete(workout);
    }

    private Workout findOwnedWorkout(UserAccount user, Long workoutId) {
        return workoutRepository.findByIdAndUser(workoutId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found"));
    }

    private void applyItems(Workout workout, List<WorkoutExerciseRequest> items) {
        int order = 1;
        for (WorkoutExerciseRequest itemRequest : items) {
            Exercise exercise = exerciseRepository.findById(itemRequest.exerciseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exercise not found: " + itemRequest.exerciseId()));

            WorkoutExercise item = new WorkoutExercise();
            item.setExercise(exercise);
            item.setExerciseOrder(order++);
            item.setSetsCount(itemRequest.sets());
            item.setRepsCount(itemRequest.reps());
            item.setWeight(itemRequest.weight());
            item.setNotes(itemRequest.notes());
            workout.addItem(item);
        }
    }

    public WorkoutResponse toResponse(Workout workout) {
        return new WorkoutResponse(
                workout.getId(),
                workout.getTitle(),
                workout.getNotes(),
                workout.getStatus(),
                workout.getScheduledAt(),
                workout.getCompletedAt(),
                workout.getCreatedAt(),
                workout.getUpdatedAt(),
                workout.getItems().stream()
                        .sorted(java.util.Comparator.comparing(WorkoutExercise::getExerciseOrder))
                        .map(item -> new WorkoutExerciseResponse(
                                item.getId(),
                                item.getExercise().getId(),
                                item.getExercise().getName(),
                                item.getExercise().getCategory(),
                                item.getExercise().getMuscleGroup(),
                                item.getExerciseOrder(),
                                item.getSetsCount(),
                                item.getRepsCount(),
                                item.getWeight(),
                                item.getNotes()
                        ))
                        .toList()
        );
    }
}
