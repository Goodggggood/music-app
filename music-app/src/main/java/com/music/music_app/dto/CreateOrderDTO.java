package com.music.music_app.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderDTO {
    
    private String orderType;
    
    private Long songId;
    
    private Integer vipDays;
    
    private BigDecimal amount;
    
    private String payChannel;
}
