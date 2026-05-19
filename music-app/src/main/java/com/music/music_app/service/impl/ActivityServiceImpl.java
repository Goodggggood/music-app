package com.music.music_app.service.impl;

import com.music.music_app.entity.Activity;
import com.music.music_app.entity.UserActivityRecord;
import com.music.music_app.repository.ActivityRepository;
import com.music.music_app.repository.UserActivityRecordRepository;
import com.music.music_app.service.ActivityService;
import com.music.music_app.service.PointsService;
import com.music.music_app.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityRepository activityRepository;
    private final UserActivityRecordRepository userActivityRecordRepository;
    private final PointsService pointsService;

    @Override
    public List<ActivityVO> listActiveActivities() {
        LocalDateTime now = LocalDateTime.now();
        List<Activity> activities = activityRepository
                .findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual("active", now, now);
        
        return activities.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void participateActivity(Long userId, Long activityId, String recordType) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("活动不存在"));
        
        // 校验活动是否有效
        LocalDateTime now = LocalDateTime.now();
        if (!"active".equals(activity.getStatus()) || 
            now.isBefore(activity.getStartTime()) || 
            now.isAfter(activity.getEndTime())) {
            throw new RuntimeException("活动未开始或已结束");
        }
        
        // 保存参与记录
        UserActivityRecord record = new UserActivityRecord();
        record.setUserId(userId);
        record.setActivityId(activityId);
        record.setRecordType(recordType);
        record.setActivityDate(LocalDate.now());
        
        // 计算奖励积分（简单实现：从ruleConfig解析或固定值）
        int rewardPoints = 10; // 默认10积分
        record.setPointsEarned(rewardPoints);
        
        userActivityRecordRepository.save(record);
        
        // 发放积分
        if (rewardPoints > 0) {
            pointsService.rewardPoints(userId, "activity_" + recordType, rewardPoints, 
                    "参与活动: " + activity.getTitle());
        }
    }

    @Override
    @Transactional
    public void dailySignIn(Long userId) {
        // 检查今日是否已签到
        if (hasSignedToday(userId)) {
            throw new RuntimeException("今日已签到");
        }
        
        // 查询签到活动（假设ID为1的固定签到活动）
        Long signInActivityId = 1L;
        Optional<Activity> signInActivity = activityRepository.findById(signInActivityId);
        
        if (signInActivity.isPresent()) {
            participateActivity(userId, signInActivityId, "sign_in");
        } else {
            // 如果没有配置活动，直接发积分
            pointsService.rewardPoints(userId, "daily_sign_in", 10, "每日签到");
        }
    }

    @Override
    public boolean hasSignedToday(Long userId) {
        Long signInActivityId = 1L;
        LocalDate today = LocalDate.now();
        
        Optional<UserActivityRecord> record = userActivityRecordRepository
                .findByUserIdAndActivityIdAndActivityDate(userId, signInActivityId, today);
        
        return record.isPresent();
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);
        return vo;
    }
}
