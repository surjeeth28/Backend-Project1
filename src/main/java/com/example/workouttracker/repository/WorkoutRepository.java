package com.example.workouttracker.repository;

import com.example.workouttracker.model.UserAccount;
import com.example.workouttracker.model.Workout;
import com.example.workouttracker.model.WorkoutStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    @EntityGraph(attributePaths = {"items", "items.exercise"})
    List<Workout> findByUserOrderByScheduledAtAsc(UserAccount user);

    @EntityGraph(attributePaths = {"items", "items.exercise"})
    List<Workout> findByUserAndStatusOrderByScheduledAtAsc(UserAccount user, WorkoutStatus status);

    @EntityGraph(attributePaths = {"items", "items.exercise"})
    Optional<Workout> findByIdAndUser(Long id, UserAccount user);

    @EntityGraph(attributePaths = {"items", "items.exercise"})
    List<Workout> findByUserAndScheduledAtBetweenOrderByScheduledAtAsc(
            UserAccount user,
            LocalDateTime from,
            LocalDateTime to
    );
}
