package com.music.music_app.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {
    
    private Long id;
    
    private String orderNo;
    
    private Long userId;
    
    private String orderType;
    
    private Long songId;
    
    private Integer vipDays;
    
    private BigDecimal amount;
    
    private String payChannel;
    
    private String status;
    
    private LocalDateTime paidAt;
    
    private LocalDateTime createdAt;
}
