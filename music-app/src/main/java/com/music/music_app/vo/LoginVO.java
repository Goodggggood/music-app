package com.music.music_app.vo;

import lombok.Data;

@Data
public class LoginVO {
    
    private UserVO user;
    
    private String accessToken;
    
    private String refreshToken;
}
