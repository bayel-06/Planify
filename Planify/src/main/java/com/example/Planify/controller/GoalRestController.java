package com.example.Planify.controller;

import com.example.Planify.dto.GoalCreateRequest;
import com.example.Planify.dto.GoalResponse;
import com.example.Planify.dto.GoalUpdateRequest;
import com.example.Planify.enums.Period;
import com.example.Planify.model.UserModel;
import com.example.Planify.repository.UserRepository;
import com.example.Planify.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
public class GoalRestController {

    private final GoalService goalService;
    private final UserRepository userRepository;

    public GoalRestController(GoalService goalService, UserRepository userRepository) {
        this.goalService = goalService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<GoalResponse> getGoalsByPeriod(
            @RequestParam Period type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        return goalService.getGoalsByPeriod(userId, type, date);
    }

    @GetMapping("/today")
    public List<GoalResponse> getTodayGoals(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return goalService.getTodayGoals(userId, targetDate);
    }

    @PostMapping
    public ResponseEntity<GoalResponse> createGoal(
            @Valid @RequestBody GoalCreateRequest request,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        GoalResponse created = goalService.createGoal(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public GoalResponse updateGoal(
            @PathVariable Long id,
            @Valid @RequestBody GoalUpdateRequest request,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        return goalService.updateGoal(userId, id, request);
    }

    @PatchMapping("/{id}/complete")
    public GoalResponse toggleComplete(
            @PathVariable Long id,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        return goalService.toggleComplete(userId, id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGoal(
            @PathVariable Long id,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);
        goalService.deleteGoal(userId, id);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId(Principal principal) {
        if (principal == null || principal.getName() == null) {
            throw new IllegalStateException("Пользователь не авторизован");
        }
        UserModel user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + principal.getName()));
        return user.getId();
    }
}