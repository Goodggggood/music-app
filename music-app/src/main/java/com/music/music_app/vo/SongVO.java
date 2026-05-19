package com.music.music_app.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SongVO {
    
    private Long id;
    
    private String title;
    
    private String artist;
    
    private String album;
    
    private String coverUrl;
    
    private String audioUrl;
    
    private String lyrics;
    
    private Integer duration;
    
    private Long categoryId;
    
    private String tags;
    
    private BigDecimal price;
    
    private Boolean isVipOnly;
    
    private Integer playCount;
    
    private String status;
    
    private LocalDateTime createdAt;
}
