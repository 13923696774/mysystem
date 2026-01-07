package com.gym.controller;

import com.gym.common.Result;
import com.gym.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    
    @Autowired
    private StatsService statsService;
    
    @GetMapping("/homepage")
    public Result<Map<String, Object>> getHomepageStats() {
        Map<String, Object> stats = statsService.getHomepageStats();
        return Result.success(stats);
    }
}
