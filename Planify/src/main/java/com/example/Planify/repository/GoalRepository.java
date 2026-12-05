package com.example.Planify.repository;

import com.example.Planify.enums.Period;
import com.example.Planify.model.GoalModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<GoalModel, Long> {

    // 1. Цели пользователя за конкретный период (YEAR / MONTH / WEEK / DAY)
    List<GoalModel> findByUser_IdAndPeriodTypeAndPeriodStartOrderByCreatedAtAsc(
            Long userId,
            Period periodType,
            LocalDate periodStart
    );

    // 2. Цели на конкретную дату (например, на сегодня для главной страницы)
    List<GoalModel> findByUser_IdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqualOrderByCreatedAtAsc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    // 3. Поиск конкретной цели конкретного пользователя (проверка владельца)
    Optional<GoalModel> findByIdAndUser_Id(Long goalId, Long userId);
}