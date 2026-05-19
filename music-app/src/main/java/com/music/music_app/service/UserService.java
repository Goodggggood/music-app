package com.music.music_app.service;

import com.music.music_app.dto.UserUpdateDTO;
import com.music.music_app.vo.UserStatsVO;
import com.music.music_app.vo.UserVO;

import java.math.BigDecimal;

public interface UserService {

    UserVO getUserInfo(Long userId);

    UserVO updateUserInfo(Long userId, UserUpdateDTO dto);

    void recharge(Long userId, BigDecimal amount, String payChannel);

    void deductBalance(Long userId, BigDecimal amount);

    void addPoints(Long userId, Integer points, String action);

    boolean isVip(Long userId);

    void upgradeVip(Long userId, Integer days);

    UserStatsVO getUserStats(Long userId);

}
