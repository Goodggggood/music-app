package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.service.FavoriteService;
import com.music.music_app.vo.PageVO;
import com.music.music_app.vo.SongVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{songId}")
    public Result<Void> addFavorite(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long songId) {
        favoriteService.addFavorite(userId, songId);
        return Result.success();
    }

    @DeleteMapping("/{songId}")
    public Result<Void> removeFavorite(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long songId) {
        favoriteService.removeFavorite(userId, songId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<PageVO<SongVO>> listFavorites(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        PageVO<SongVO> vo = favoriteService.listFavorites(userId, pageable);
        return Result.success(vo);
    }
}
