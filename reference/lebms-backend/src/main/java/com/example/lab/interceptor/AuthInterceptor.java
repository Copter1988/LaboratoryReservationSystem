package com.example.lab.interceptor;

import com.example.lab.utils.JwtUtil;
import com.example.lab.utils.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 登录鉴权拦截器：
 * 1. 校验 Authorization: Bearer <token>，解析出用户并放入 UserContext；
 * 2. 根据 @RequireRole 注解做角色级访问控制。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null) {
            return write(response, 401, "未登录，请先登录");
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.getSubject());
            String role = claims.get("role", String.class);
            UserContext.set(userId, role);

            HandlerMethod hm = (HandlerMethod) handler;
            RequireRole rr = hm.getMethodAnnotation(RequireRole.class);
            if (rr == null) {
                rr = hm.getBeanType().getAnnotation(RequireRole.class);
            }
            if (rr != null && rr.value().length > 0
                    && !Arrays.asList(rr.value()).contains(role)) {
                return write(response, 403, "权限不足，无权访问该接口");
            }
            return true;
        } catch (Exception e) {
            return write(response, 401, "登录已过期，请重新登录");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }

    private boolean write(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + msg + "\",\"data\":null}");
        return false;
    }
}
