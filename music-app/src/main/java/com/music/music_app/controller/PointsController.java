package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.service.PointsService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.PointsRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;

    @GetMapping("/records")
    public Result<PageVO<PointsRecordVO>> getPointsRecords(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        PageVO<PointsRecordVO> vo = pointsService.getPointsRecords(userId, pageable);
        return Result.success(vo);
    }

    @PostMapping("/exchange")
    public Result<Void> exchangePoints(
            @RequestAttribute("userId") Long userId,
            @RequestParam Integer points,
            @RequestParam String exchangeType) {
        pointsService.exchangePoints(userId, points, exchangeType);
        return Result.success();
    }

    @PostMapping("/reward")
    public Result<Void> rewardPoints(
            @RequestAttribute("userId") Long userId,
            @RequestParam String action,
            @RequestParam Integer points,
            @RequestParam String description) {
        pointsService.rewardPoints(userId, action, points, description);
        return Result.success();
    }
}
