package com.example.workouttracker.controller;

import com.example.workouttracker.dto.WorkoutRequest;
import com.example.workouttracker.dto.WorkoutResponse;
import com.example.workouttracker.dto.WorkoutStatusUpdateRequest;
import com.example.workouttracker.model.WorkoutStatus;
import com.example.workouttracker.service.AuthService;
import com.example.workouttracker.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workouts")
@Tag(name = "Workouts")
@SecurityRequirement(name = "bearerAuth")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final AuthService authService;

    public WorkoutController(WorkoutService workoutService, AuthService authService) {
        this.workoutService = workoutService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a workout with multiple exercises")
    public WorkoutResponse createWorkout(@Valid @RequestBody WorkoutRequest request, Authentication authentication) {
        return workoutService.createWorkout(authService.getAuthenticatedUser(authentication.getName()), request);
    }

    @GetMapping
    @Operation(summary = "List workouts for the authenticated user, optionally filtered by status")
    public List<WorkoutResponse> listWorkouts(
            @RequestParam(required = false) WorkoutStatus status,
            Authentication authentication
    ) {
        return workoutService.listWorkouts(authService.getAuthenticatedUser(authentication.getName()), status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single workout owned by the authenticated user")
    public WorkoutResponse getWorkout(@PathVariable Long id, Authentication authentication) {
        return workoutService.getWorkout(authService.getAuthenticatedUser(authentication.getName()), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a workout and its exercise items")
    public WorkoutResponse updateWorkout(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutRequest request,
            Authentication authentication
    ) {
        return workoutService.updateWorkout(authService.getAuthenticatedUser(authentication.getName()), id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update workout status, useful for marking a workout completed")
    public WorkoutResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutStatusUpdateRequest request,
            Authentication authentication
    ) {
        return workoutService.updateStatus(authService.getAuthenticatedUser(authentication.getName()), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a workout owned by the authenticated user")
    public void deleteWorkout(@PathVariable Long id, Authentication authentication) {
        workoutService.deleteWorkout(authService.getAuthenticatedUser(authentication.getName()), id);
    }
}
