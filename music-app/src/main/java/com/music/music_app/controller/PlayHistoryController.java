package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.service.PlayHistoryService;
import com.music.music_app.vo.PlayHistoryVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/play-history")
@RequiredArgsConstructor
public class PlayHistoryController {

    private final PlayHistoryService playHistoryService;

    @PostMapping("/{songId}")
    public Result<Void> recordPlay(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long songId,
            @RequestParam Integer progress,
            @RequestParam Integer duration) {
        playHistoryService.recordPlay(userId, songId, progress, duration);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<PlayHistoryVO>> getUserPlayHistory(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "50") Integer limit) {
        List<PlayHistoryVO> list = playHistoryService.getHistory(userId, limit);
        return Result.success(list);
    }

    @GetMapping("/recommend")
    public Result<List<SongVO>> getRecommendations(@RequestAttribute("userId") Long userId) {
        List<SongVO> list = playHistoryService.getRecommendations(userId);
        return Result.success(list);
    }
}
