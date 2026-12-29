package com.projectpulse.ProjectPulse.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjectPulseController {

    @GetMapping("/api/test")
    public String test() {
        return "ProjectPulse API is working!";
    }

    @GetMapping("/")
    public String home() {
        return "Welcome to ProjectPulse!";
    }
}