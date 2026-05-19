package com.music.music_app.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiGenerationRecordVO {
    
    private Long id;
    
    private Long userId;
    
    private String genType;
    
    private String inputPrompt;
    
    private String outputResult;
    
    private String modelName;
    
    private Integer costTokens;
    
    private String status;
    
    private String errorMsg;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime completedAt;
}
