package com.melodystream.server.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.melodystream.server.common.ApiResponse;
import com.melodystream.server.common.UserContext;
import com.melodystream.server.utils.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    public JwtAuthFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // 登录、注册、验证码等接口放行
        if (path.startsWith("/api/v1/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 非 /api/v1/ 路径放行
        if (!path.startsWith("/api/v1/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 公开接口放行（无需登录）
        if (path.startsWith("/api/v1/discover/") || path.startsWith("/api/v1/search")
                || path.startsWith("/api/v1/ai/")
                || path.startsWith("/api/v1/artists") || path.startsWith("/api/v1/albums")
                || path.startsWith("/api/v1/lyric/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 提取 token
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(BEARER_PREFIX)) {
            writeJson(response, ApiResponse.error(401, "未登录或token缺失"));
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (!jwtTokenProvider.validateToken(token)) {
            writeJson(response, ApiResponse.error(401, "token无效或已过期"));
            return;
        }

        // 将用户ID存入上下文
        UserContext.set(jwtTokenProvider.getUserId(token));

        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }

    private void writeJson(HttpServletResponse response, ApiResponse<?> result) throws IOException {
        response.setContentType("application/json;charset=utf-8");
        response.setStatus(200);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
