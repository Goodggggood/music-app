package com.music.music_app.dto;

import lombok.Data;

@Data
public class SongQueryDTO {
    
    private Long categoryId;
    
    private Boolean isVipOnly;
    
    private String keyword;
    
    private Integer page = 0;
    
    private Integer size = 20;
}
