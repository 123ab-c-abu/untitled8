package com.campus.forum.config;

import com.campus.forum.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.regex.Pattern;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    /** 游客可访问的 GET 接口（正则精确匹配，避免误放行） */
    private static final List<Pattern> PUBLIC_GET_PATTERNS = List.of(
            Pattern.compile("^/api/posts$"),
            Pattern.compile("^/api/posts/\\d+$"),
            Pattern.compile("^/api/boards$"),
            Pattern.compile("^/api/comments/post/\\d+$"),
            Pattern.compile("^/api/users/\\d+$"),
            Pattern.compile("^/api/users/\\d+/posts$")
    );

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        if ("/api/auth/login".equals(uri) || "/api/auth/register".equals(uri)) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Claims claims = token == null ? null : jwtUtil.parse(token);

        if (claims != null) {
            request.setAttribute("userId", Long.valueOf(claims.getSubject()));
            request.setAttribute("role", claims.get("role", String.class));
            return true;
        }

        // 无有效 token：仅放行公开的 GET 接口
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            for (Pattern pattern : PUBLIC_GET_PATTERNS) {
                if (pattern.matcher(uri).matches()) {
                    return true;
                }
            }
        }

        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"data\":null}");
        return false;
    }
}