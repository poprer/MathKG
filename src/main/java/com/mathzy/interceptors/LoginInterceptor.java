//package com.mathzy.interceptors;
//
//import com.mathzy.utils.JwtUtil;
//import com.mathzy.utils.ThreadLocalUtil;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.http.HttpMethod;
//import org.springframework.stereotype.Component;
//import org.springframework.web.servlet.HandlerInterceptor;
//
//@Component
//public class LoginInterceptor implements HandlerInterceptor {
//
//    private final JwtUtil jwtUtil;
//
//    public LoginInterceptor(JwtUtil jwtUtil) {
//        this.jwtUtil = jwtUtil;
//    }
//
//    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
//            throws Exception {
//
//        String path = request.getRequestURI();
//
//        // ✅ 1) 放行 OPTIONS（跨域预检）
//        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
//            return true;
//        }
//
//        // ✅ 2) 放行登录 / 注册
//        if ("/api/auth/register".equals(path) || "/api/auth/login".equals(path)) {
//            return true;
//        }
//
//        // ✅ 3) 非 /api/** 的资源（比如 uploads 静态资源）放行
//        // 你也可以改成更严格：只拦截 /api/**
//        if (!path.startsWith("/api/")) {
//            return true;
//        }
//
//        // ✅ 4) 校验 Authorization: Bearer <token>
//        String auth = request.getHeader("Authorization");
//        String token = extractBearerToken(auth);
//        if (token == null || token.isBlank()) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            return false;
//        }
//
//        try {
//            Long userId = jwtUtil.getUserId(token); // ✅ 这里依赖你 JwtUtil 的 sub
//            ThreadLocalUtil.set(userId);            // ✅ 放进 ThreadLocal
//            return true;
//        } catch (Exception e) {
//            // token 无效 / 过期 / 签名不对
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            return false;
//        }
//    }
//
//    @Override
//    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
//            throws Exception {
//        // ✅ 防止 ThreadLocal 泄漏
//        ThreadLocalUtil.remove();
//    }
//
//    private String extractBearerToken(String authHeader) {
//        if (authHeader == null) return null;
//        String prefix = "Bearer ";
//        if (authHeader.startsWith(prefix)) {
//            return authHeader.substring(prefix.length()).trim();
//        }
//        return null;
//    }
//}
package com.mathzy.interceptors;

import com.mathzy.utils.JwtUtil;
import com.mathzy.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoginInterceptor.class);

    private final JwtUtil jwtUtil;

    public LoginInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String method = request.getMethod();
        String path = request.getRequestURI();
        String auth = request.getHeader("Authorization");

        log.info("[Auth] incoming {} {}", method, path);

        // 1) 放行 OPTIONS（跨域预检）
        if (HttpMethod.OPTIONS.matches(method)) {
            log.info("[Auth] PASS: preflight OPTIONS");
            return true;
        }

        // 2) 放行登录/注册
        if ("/api/auth/register".equals(path) || "/api/auth/login".equals(path)) {
            log.info("[Auth] PASS: public endpoint {}", path);
            return true;
        }

        // 3) 非 /api/** 放行
        if (!path.startsWith("/api/")) {
            log.info("[Auth] PASS: non-api resource {}", path);
            return true;
        }

        // 4) 校验 token
        String token = extractBearerToken(auth);
        if (token == null || token.isBlank()) {
            log.warn("[Auth] BLOCK: missing/blank Authorization header. auth={}", auth);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // 打印 token 前后各几位，避免泄露完整 token
        log.info("[Auth] token={}", maskToken(token));

        try {
            Long userId = jwtUtil.getUserId(token);
            ThreadLocalUtil.set(userId);
            log.info("[Auth] PASS: userId={}", userId);
            return true;
        } catch (Exception e) {
            log.warn("[Auth] BLOCK: invalid token. reason={}", e.toString());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
        ThreadLocalUtil.remove();
        if (ex != null) {
            log.error("[Auth] afterCompletion exception: {}", ex.toString(), ex);
        }
    }

    private String extractBearerToken(String authHeader) {
        if (authHeader == null) return null;
        String prefix = "Bearer ";
        if (authHeader.startsWith(prefix)) {
            return authHeader.substring(prefix.length()).trim();
        }
        return null;
    }

    private String maskToken(String token) {
        if (token.length() <= 12) return "***";
        return token.substring(0, 6) + "..." + token.substring(token.length() - 6);
    }
}
