package com.music.music_app.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityVO {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private String activityType;
    
    private String ruleConfig;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private String status;
}
