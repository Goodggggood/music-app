package com.music.music_app.service.impl;

import com.music.music_app.dto.UserUpdateDTO;
import com.music.music_app.entity.User;
import com.music.music_app.repository.UserFavoriteRepository;
import com.music.music_app.repository.UserRepository;
import com.music.music_app.service.PlayHistoryService;
import com.music.music_app.service.PointsService;
import com.music.music_app.service.UserService;
import com.music.music_app.vo.UserStatsVO;
import com.music.music_app.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PointsService pointsService;
    private final UserFavoriteRepository userFavoriteRepository;
    private final PlayHistoryService playHistoryService;

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 检查VIP是否过期
        if (user.getVipExpireAt() != null && user.getVipExpireAt().isBefore(LocalDateTime.now())) {
            user.setVipLevel(0);
            userRepository.save(user);
        }
        
        return convertToVO(user);
    }

    @Override
    public UserVO updateUserInfo(Long userId, UserUpdateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getAvatarUrl() != null) {
            user.setAvatarUrl(dto.getAvatarUrl());
        }
        
        userRepository.save(user);
        return convertToVO(user);
    }

    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount, String payChannel) {
        // 创建充值订单，等待支付回调
        // 实际实现在OrderService中处理回调
    }

    @Override
    @Transactional
    public void deductBalance(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("余额不足");
        }
        
        user.setBalance(user.getBalance().subtract(amount));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void addPoints(Long userId, Integer points, String action) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setPoints(user.getPoints() + points);
        userRepository.save(user);
        
        // 记录积分流水
        pointsService.rewardPoints(userId, action, points, "增加积分");
    }

    @Override
    public boolean isVip(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        return user.getVipLevel() > 0 && 
               user.getVipExpireAt() != null && 
               user.getVipExpireAt().isAfter(LocalDateTime.now());
    }

    @Override
    @Transactional
    public void upgradeVip(Long userId, Integer days) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 计算新的过期时间
        LocalDateTime expireAt = user.getVipExpireAt();
        if (expireAt == null || expireAt.isBefore(LocalDateTime.now())) {
            expireAt = LocalDateTime.now();
        }
        user.setVipExpireAt(expireAt.plusDays(days));
        
        // 根据天数计算VIP等级
        int newLevel = calculateVipLevel(days);
        if (newLevel > user.getVipLevel()) {
            user.setVipLevel(newLevel);
        }
        
        // 赠送积分：1天=10积分
        int bonusPoints = days * 10;
        user.setPoints(user.getPoints() + bonusPoints);
        
        userRepository.save(user);
        pointsService.rewardPoints(userId, "vip_upgrade", bonusPoints, "VIP升级赠送");
    }

    private int calculateVipLevel(Integer days) {
        if (days >= 365) return 3; // 黄金
        if (days >= 180) return 2; // 白银
        if (days >= 30) return 1;  // 青铜
        return 0;
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setVip(isVip(user.getId()));
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatsVO getUserStats(Long userId) {
        // 1. 查询用户基本信息
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 2. 统计收藏歌曲数
        Long favoriteCount = userFavoriteRepository.countByUserId(userId);

        // 3. 统计播放总次数
        Long playCount = playHistoryService.getTotalPlayCount(userId);

        // 4. 组装返回对象
        UserStatsVO vo = new UserStatsVO();
        vo.setFavoriteCount(favoriteCount);
        vo.setPlayCount(playCount);
        vo.setPoints(user.getPoints());
        vo.setBalance(user.getBalance());
        vo.setIsVip(user.getVipLevel() > 0);
        vo.setVipLevel(user.getVipLevel());
        
        return vo;
    }



}
