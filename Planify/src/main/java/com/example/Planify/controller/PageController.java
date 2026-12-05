package com.example.Planify.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/goals")
    public String goalsPage() {
        return "goals";
    }

    @GetMapping("/events")
    public String eventsPage() {
        return "events";
    }

    @GetMapping("/thoughts")
    public String thoughtsPage() {
        return "thoughts";
    }

    @GetMapping("/habits")
    public String habitsPage() {
        return "hibits"; // файл у тебя называется hibits.html (с опечаткой)
    }
}