package com.music.music_app.controller;

import com.music.music_app.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "music-app");
        data.put("timestamp", LocalDateTime.now());
        return Result.success(data);
    }

    @GetMapping("/health")
    public Result<String> healthCheck() {
        return Result.success("OK");
    }
}
