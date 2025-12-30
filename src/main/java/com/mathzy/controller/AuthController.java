package com.mathzy.controller;

import com.mathzy.dto.AuthResponse;
import com.mathzy.dto.LoginRequest;
import com.mathzy.dto.RegisterRequest;
import com.mathzy.service.AuthService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin // 前后端分离时避免跨域（开发用）
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }
}
