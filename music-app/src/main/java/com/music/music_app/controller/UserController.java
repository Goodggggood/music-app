package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.dto.UserUpdateDTO;
import com.music.music_app.service.UserService;
import com.music.music_app.vo.UserVO;
import lombok.RequiredArgsConstructor;
import com.music.music_app.vo.UserStatsVO;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;


@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor

public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Result<UserVO> getUserInfo(@RequestAttribute("userId") Long userId) {
        UserVO vo = userService.getUserInfo(userId);
        return Result.success(vo);
    }

    @PutMapping("/info")
    public Result<UserVO> updateUserInfo(
            @RequestAttribute("userId") Long userId,
            @RequestBody UserUpdateDTO dto) {
        UserVO vo = userService.updateUserInfo(userId, dto);
        return Result.success(vo);
    }

    @PostMapping("/recharge")
    public Result<Void> recharge(
            @RequestAttribute("userId") Long userId,
            @RequestParam BigDecimal amount,
            @RequestParam String payChannel) {
        userService.recharge(userId, amount, payChannel);
        return Result.success();
    }

    @GetMapping("/balance")
    public Result<BigDecimal> getBalance(@RequestAttribute("userId") Long userId) {
        UserVO vo = userService.getUserInfo(userId);
        return Result.success(vo.getBalance());
    }

    @GetMapping("/points")
    public Result<Integer> getPoints(@RequestAttribute("userId") Long userId) {
        UserVO vo = userService.getUserInfo(userId);
        return Result.success(vo.getPoints());
    }

    @GetMapping("/vip/check")
    public Result<Boolean> checkVip(@RequestAttribute("userId") Long userId) {
        Boolean isVip = userService.isVip(userId);
        return Result.success(isVip);
    }
    
    @GetMapping("/stats")
    public Result<UserStatsVO> getUserStats(@RequestAttribute("userId") Long userId) {
        UserStatsVO vo = userService.getUserStats(userId);
        return Result.success(vo);
    }
    
}
