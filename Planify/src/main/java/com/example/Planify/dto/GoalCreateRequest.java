package com.example.Planify.dto;

import com.example.Planify.enums.Period;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class GoalCreateRequest {

    @NotBlank(message = "Введите название цели")
    @Size(max = 255, message = "Максимум 255 символов")
    private String title;

    private String description;

    @NotNull(message = "Укажите тип периода")
    private Period periodType;

    @NotNull(message = "Укажите дату начала периода")
    private LocalDate periodStart;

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
}