package com.music.music_app.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PointsRecordVO {
    
    private Long id;
    
    private Long userId;
    
    private String actionType;
    
    private Integer points;
    
    private String action;
    
    private String description;
    
    private LocalDateTime createdAt;
}
