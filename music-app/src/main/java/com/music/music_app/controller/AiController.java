package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.service.AiService;
import com.music.music_app.vo.AiGenerationRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/generate/playlist")
    public Result<String> generatePlaylist(
            @RequestAttribute("userId") Long userId,
            @RequestParam String description) {
        String result = aiService.generatePlaylist(description, userId);
        return Result.success(result);
    }

    @PostMapping("/generate/lyrics")
    public Result<String> generateLyrics(
            @RequestAttribute("userId") Long userId,
            @RequestParam String theme) {
        String result = aiService.generateLyrics(theme, userId);
        return Result.success(result);
    }

    @PostMapping("/chat")
    public Result<String> chatWithAi(
            @RequestAttribute("userId") Long userId,
            @RequestParam String message) {
        String result = aiService.chatWithAi(message, userId);
        return Result.success(result);
    }

    @GetMapping("/records")
    public Result<List<AiGenerationRecordVO>> getGenerationHistory(
            @RequestAttribute("userId") Long userId) {
        List<AiGenerationRecordVO> list = aiService.getGenerationHistory(userId);
        return Result.success(list);
    }
}
