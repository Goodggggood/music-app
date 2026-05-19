package com.music.music_app.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserVO {
    
    private Long id;
    
    private String phone;
    
    private String nickname;
    
    private String avatarUrl;
    
    private Integer vipLevel;
    
    private LocalDateTime vipExpireAt;
    
    private BigDecimal balance;
    
    private Integer points;
    
    private String status;
    
    private Boolean vip;
    
    private LocalDateTime createdAt;
}
