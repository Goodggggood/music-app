package com.music.music_app.service.impl;

import com.music.music_app.dto.LoginDTO;
import com.music.music_app.dto.RegisterDTO;
import com.music.music_app.entity.User;
import com.music.music_app.repository.UserRepository;
import com.music.music_app.service.AuthService;
import com.music.music_app.util.JwtUtil;
import com.music.music_app.vo.LoginVO;
import com.music.music_app.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public UserVO register(RegisterDTO dto) {
        // 校验手机号是否已存在
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new RuntimeException("手机号已注册");
        }
        
        // 创建用户
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setVipLevel(0);
        user.setBalance(java.math.BigDecimal.ZERO);
        user.setPoints(0);
        user.setStatus("active");
        
        userRepository.save(user);
        
        return convertToVO(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        // 按手机号查询用户
        User user = userRepository.findByPhone(dto.getPhone())
                .orElseThrow(() -> new RuntimeException("手机号或密码错误"));
        
        // 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("手机号或密码错误");
        }
        
        // 检查用户状态
        if (!"active".equals(user.getStatus())) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 生成JWT Token
        String accessToken = jwtUtil.generateAccessToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setUser(convertToVO(user));
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        
        return loginVO;
    }

    @Override
    public String refreshToken(String refreshToken) {
        // 验证refreshToken并生成新的accessToken
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh Token无效或已过期");
        }
        Long userId = jwtUtil.extractUserId(refreshToken);
        return jwtUtil.generateAccessToken(userId);
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
