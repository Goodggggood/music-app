package com.music.music_app.service;

import com.music.music_app.vo.ActivityVO;

import java.util.List;

public interface ActivityService {

    List<ActivityVO> listActiveActivities();

    void participateActivity(Long userId, Long activityId, String recordType);

    void dailySignIn(Long userId);

    boolean hasSignedToday(Long userId);
}
