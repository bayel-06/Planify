package com.example.Planify.dto;

import com.example.Planify.enums.Period;
import com.example.Planify.model.GoalModel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class GoalResponse {

    private Long id;
    private String title;
    private String description;
    private Period periodType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private boolean completed;
    private LocalDateTime createdAt;

    public static GoalResponse fromEntity(GoalModel goal) {
        GoalResponse res = new GoalResponse();
        res.setId(goal.getId());
        res.setTitle(goal.getTitle());
        res.setDescription(goal.getDescription());
        res.setPeriodType(goal.getPeriodType());
        res.setPeriodStart(goal.getPeriodStart());
        res.setPeriodEnd(goal.getPeriodEnd());
        res.setCompleted(goal.isCompleted());
        res.setCreatedAt(goal.getCreatedAt());
        return res;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Period getPeriodType() {
        return periodType;
    }

    public void setPeriodType(Period periodType) {
        this.periodType = periodType;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}