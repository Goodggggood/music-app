package com.music.music_app.config;

import com.music.music_app.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    
    // 不需要认证的接口
    private static final String[] WHITE_LIST = {
            "/health",
            "/api/auth/login",
            "/api/auth/register",
            "/api/song/list",
            "/api/song/search",
            "/api/order/pay/callback",
            "/images/",
            "/audio/"
    };
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String requestPath = request.getRequestURI();
        System.out.println("=== JWT过滤器收到请求: " + requestPath + " ===");
        log.info("JWT过滤器收到请求: {}", requestPath);
        
        // 白名单接口直接放行
        if (isWhiteList(requestPath)) {
            log.info("请求在白名单中，直接放行: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }
        
        // 获取请求头中的 token
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("请求缺少有效的Authorization头: {}", requestPath);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或token无效\",\"data\":null}");
            return;
        }
        
        // 提取 token
        String token = authHeader.substring(7);
        
        // 验证 token
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token验证失败: {}", requestPath);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"token已过期或无效\",\"data\":null}");
            return;
        }
        
        // 解析用户ID并存入 request 属性
        Long userId = jwtUtil.extractUserId(token);
        request.setAttribute("userId", userId);
        log.debug("用户 {} 请求 {}", userId, requestPath);
        
        // 设置 Spring Security 认证上下文
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * 判断请求路径是否在白名单中
     */
    private boolean isWhiteList(String requestPath) {
        for (String path : WHITE_LIST) {
            if (requestPath.startsWith(path)) {
                System.out.println("=== 路径匹配白名单: " + requestPath + " startsWith " + path + " ===");
                return true;
            }
        }
        System.out.println("=== 路径不在白名单中: " + requestPath + " ===");
        return false;
    }
}
