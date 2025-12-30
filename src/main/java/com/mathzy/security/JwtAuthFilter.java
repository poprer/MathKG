package com.mathzy.security;

import com.mathzy.utils.AuthUtil;
import com.mathzy.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println(">>> JwtAuthFilter hit: " + request.getMethod() + " " + request.getRequestURI());
        System.out.println(">>> Authorization: " + request.getHeader("Authorization"));

        String auth = request.getHeader("Authorization");
        String token = AuthUtil.extractBearerToken(auth);

        if (token != null && !token.isBlank()) {
            try {
                var claims = jwtUtil.parse(token).getBody();
                String userId = claims.getSubject();
                String role = (String) claims.get("role");

                var authToken = new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        role == null ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception e) {
                System.out.println(">>> JWT parse failed!");
                e.printStackTrace();
            }
        }

        filterChain.doFilter(request, response);
    }
}
