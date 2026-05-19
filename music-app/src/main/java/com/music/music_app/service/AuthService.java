package com.music.music_app.service;

import com.music.music_app.dto.LoginDTO;
import com.music.music_app.dto.RegisterDTO;
import com.music.music_app.vo.LoginVO;
import com.music.music_app.vo.UserVO;

public interface AuthService {

    UserVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    String refreshToken(String refreshToken);
}
