package com.music.music_app.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UserStatsVO{
    private Long favoriteCount;
    private Long playCount;
    private Integer points;
    private BigDecimal balance;
    private Boolean isVip;
    private Integer vipLevel;


}