package com.music.music_app.controller;

import com.music.music_app.common.Result;
import com.music.music_app.dto.LoginDTO;
import com.music.music_app.dto.RegisterDTO;
import com.music.music_app.service.AuthService;
import com.music.music_app.vo.LoginVO;
import com.music.music_app.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        UserVO vo = authService.register(dto);
        return Result.success(vo);
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success(vo);
    }
}
