package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.service.ActivityService;
import com.music.music_app.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/list")
    public Result<List<ActivityVO>> listActiveActivities() {
        List<ActivityVO> list = activityService.listActiveActivities();
        return Result.success(list);
    }

    @PostMapping("/{activityId}/join")
    public Result<Void> joinActivity(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long activityId) {
        activityService.participateActivity(userId, activityId, "join");
        return Result.success();
    }

    @PostMapping("/daily-sign-in")
    public Result<Void> dailySignIn(@RequestAttribute("userId") Long userId) {
        activityService.dailySignIn(userId);
        return Result.success();
    }
}
