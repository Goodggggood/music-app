package com.music.music_app.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlayHistoryVO {
    
    private Long id;
    
    private Long userId;
    
    private Long songId;
    
    private String songTitle;
    
    private String songArtist;
    
    private String songCoverUrl;
    
    private Integer progress;
    
    private Integer duration;
    
    private LocalDateTime playedAt;
}
