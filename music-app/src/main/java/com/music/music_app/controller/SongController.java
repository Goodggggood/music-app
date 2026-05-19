package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.dto.SongQueryDTO;
import com.music.music_app.dto.SongUploadDTO;
import com.music.music_app.service.SongService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/song")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping("/list")
    public Result<PageVO<SongVO>> listSongs(SongQueryDTO query) {
        PageVO<SongVO> vo = songService.listSongs(query);
        return Result.success(vo);
    }

    @GetMapping("/{songId}")
    public Result<SongVO> getSongDetail(
            @PathVariable Long songId,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        SongVO vo = songService.getSongDetail(songId, userId);
        return Result.success(vo);
    }

    @GetMapping("/search")
    public Result<List<SongVO>> searchSongs(@RequestParam String keyword) {
        List<SongVO> list = songService.searchSongs(keyword);
        return Result.success(list);
    }

    @PostMapping("/upload")
    public Result<Void> uploadSong(@RequestBody SongUploadDTO dto) {
        songService.uploadSong(dto);
        return Result.success();
    }

    @PostMapping("/{songId}/play")
    public Result<Void> incrementPlayCount(@PathVariable Long songId) {
        songService.incrementPlayCount(songId);
        return Result.success();
    }
}
