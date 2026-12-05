package com.example.Planify.service;

import com.example.Planify.dto.GoalCreateRequest;
import com.example.Planify.dto.GoalResponse;
import com.example.Planify.dto.GoalUpdateRequest;
import com.example.Planify.enums.Period;
import com.example.Planify.model.GoalModel;
import com.example.Planify.model.UserModel;
import com.example.Planify.repository.GoalRepository;
import com.example.Planify.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalService(GoalRepository goalRepository, UserRepository userRepository) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
    }

    public List<GoalResponse> getGoalsByPeriod(Long userId, Period type, LocalDate date) {
        return goalRepository
                .findByUser_IdAndPeriodTypeAndPeriodStartOrderByCreatedAtAsc(userId, type, date)
                .stream()
                .map(GoalResponse::fromEntity)
                .toList();
    }

    public List<GoalResponse> getTodayGoals(Long userId, LocalDate today) {
        return goalRepository
                .findByUser_IdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqualOrderByCreatedAtAsc(
                        userId, today, today
                )
                .stream()
                .map(GoalResponse::fromEntity)
                .toList();
    }

    @Transactional
    public GoalResponse createGoal(Long userId, GoalCreateRequest request) {
        UserModel user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + userId));

        LocalDate start = request.getPeriodStart();
        LocalDate end = calculatePeriodEnd(request.getPeriodType(), start);

        GoalModel goal = new GoalModel();
        goal.setUser(user);
        goal.setTitle(request.getTitle().trim());
        goal.setDescription(request.getDescription() != null && !request.getDescription().isBlank()
                ? request.getDescription().trim()
                : null);
        goal.setPeriodType(request.getPeriodType());
        goal.setPeriodStart(start);
        goal.setPeriodEnd(end);
        goal.setCompleted(false);

        GoalModel saved = goalRepository.save(goal);
        return GoalResponse.fromEntity(saved);
    }

    @Transactional
    public GoalResponse updateGoal(Long userId, Long goalId, GoalUpdateRequest request) {
        GoalModel goal = goalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Цель не найдена или доступ запрещён"));

        goal.setTitle(request.getTitle().trim());
        goal.setDescription(request.getDescription() != null && !request.getDescription().isBlank()
                ? request.getDescription().trim()
                : null);

        GoalModel updated = goalRepository.save(goal);
        return GoalResponse.fromEntity(updated);
    }

    @Transactional
    public GoalResponse toggleComplete(Long userId, Long goalId) {
        GoalModel goal = goalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Цель не найдена или доступ запрещён"));

        goal.setCompleted(!goal.isCompleted());
        GoalModel updated = goalRepository.save(goal);
        return GoalResponse.fromEntity(updated);
    }

    @Transactional
    public void deleteGoal(Long userId, Long goalId) {
        GoalModel goal = goalRepository.findByIdAndUser_Id(goalId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Цель не найдена или доступ запрещён"));

        goalRepository.delete(goal);
    }

    private LocalDate calculatePeriodEnd(Period periodType, LocalDate start) {
        return switch (periodType) {
            case YEAR -> LocalDate.of(start.getYear(), 12, 31);
            case MONTH -> start.with(TemporalAdjusters.lastDayOfMonth());
            case WEEK -> start.plusDays(6);
            case DAY -> start;
        };
    }
}