package com.mathzy.service;

import com.mathzy.dto.AuthResponse;
import com.mathzy.dto.LoginRequest;
import com.mathzy.dto.RegisterRequest;
import com.mathzy.entity.mysql.UserEntity;
import com.mathzy.repository.mysql.UserRepository;
import com.mathzy.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    @Autowired
    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }


    public AuthResponse register(RegisterRequest req) {
        if(userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("该用户名已有，请换一个");
        }
        if (req.getUsername() == null || req.getUsername().isBlank()) {
            throw new RuntimeException("username 不能为空");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new RuntimeException("password 不能为空");
        }

        UserEntity u = new UserEntity();
        u.setUsername(req.getUsername().trim());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setNickname(req.getNickname()); // 可为空
        u.setRole("user");

        UserEntity saved = userRepository.save(u);

        // ✅ JWT
        String token = jwtUtil.generateToken(saved.getId(), saved.getUsername(), saved.getRole());
        return new AuthResponse(saved.getId(), saved.getUsername(), saved.getRole(), token);
    }

    public AuthResponse login(LoginRequest req) {
        if (req == null) throw new RuntimeException("请求不能为空");
        if (req.getUsername() == null || req.getUsername().isBlank()) {
            throw new RuntimeException("username 不能为空");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new RuntimeException("password 不能为空");
        }

        String username = req.getUsername().trim();

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // ✅ JWT
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new AuthResponse(user.getId(), user.getUsername(), user.getRole(), token);
    }
}
