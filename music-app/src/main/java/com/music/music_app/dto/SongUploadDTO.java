package com.music.music_app.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SongUploadDTO {
    
    private String title;
    
    private String artist;
    
    private String album;
    
    private String audioUrl;
    
    private String coverUrl;
    
    private String lyrics;
    
    private Integer duration;
    
    private Long categoryId;
    
    private String tags;
    
    private BigDecimal price;
    
    private Boolean isVipOnly;
}
