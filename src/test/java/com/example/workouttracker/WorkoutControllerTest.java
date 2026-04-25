package com.example.workouttracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void workoutsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/workouts"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCanCreateAndViewOwnWorkout() throws Exception {
        String token = signupAndGetToken("maya@example.com");

        String body = """
                {
                  "title": "Leg Day",
                  "notes": "Focus on squat depth",
                  "scheduledAt": "2099-05-01T18:30:00",
                  "items": [
                    {
                      "exerciseId": 5,
                      "sets": 5,
                      "reps": 5,
                      "weight": 100.0,
                      "notes": "Heavy sets"
                    }
                  ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Leg Day"))
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        long workoutId = node.get("id").asLong();

        mockMvc.perform(get("/api/workouts/" + workoutId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].exerciseName").value("Squat"));
    }

    @Test
    void oneUserCannotAccessAnotherUsersWorkout() throws Exception {
        String ownerToken = signupAndGetToken("owner@example.com");
        String strangerToken = signupAndGetToken("stranger@example.com");

        String createBody = """
                {
                  "title": "Back Day",
                  "notes": "Pull focus",
                  "scheduledAt": "2099-05-02T07:00:00",
                  "items": [
                    {
                      "exerciseId": 3,
                      "sets": 4,
                      "reps": 10,
                      "weight": 0,
                      "notes": "Strict form"
                    }
                  ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        long workoutId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/workouts/" + workoutId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + strangerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void completedWorkoutStatusCanBeUpdated() throws Exception {
        String token = signupAndGetToken("status@example.com");

        String createBody = """
                {
                  "title": "Push Day",
                  "notes": "Chest and shoulders",
                  "scheduledAt": "2099-05-03T09:00:00",
                  "items": [
                    {
                      "exerciseId": 1,
                      "sets": 4,
                      "reps": 8,
                      "weight": 70.0,
                      "notes": "Last set AMRAP"
                    }
                  ]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/workouts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        long workoutId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        String updateBody = """
                {
                  "status": "COMPLETED",
                  "notes": "Finished all sets",
                  "completedAt": "2099-05-03T10:15:00"
                }
                """;

        mockMvc.perform(patch("/api/workouts/" + workoutId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completedAt").value("2099-05-03T10:15:00"));
    }

    private String signupAndGetToken(String email) throws Exception {
        String body = """
                {
                  "fullName": "Test User",
                  "email": "%s",
                  "password": "StrongPass123"
                }
                """.formatted(email);

        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
