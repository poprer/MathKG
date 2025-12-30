package com.mathzy.controller;

import com.mathzy.dto.update.UpdateAllRequest;
import com.mathzy.entity.mysql.UserEntity;
import com.mathzy.repository.mysql.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserMeController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserMeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ✅ GET /api/me
    @GetMapping("/me")
    public Map<String, Object> me() {
        UserEntity user = requireLogin();

        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname(),
                "role", user.getRole(),
                "avatar", user.getAvatar() == null ? "" : user.getAvatar()
        );
    }

    // ✅ PUT /api/me 修改昵称
    @PutMapping("/me")
    public Map<String, Object> updateMe(@RequestBody UpdateAllRequest req) {
        UserEntity user = requireLogin();

        String nickname = req.getNickname();
        if (nickname == null || nickname.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nickname 不能为空");
        }

        user.setNickname(nickname.trim());
        userRepository.save(user);
        return Map.of("ok", true, "nickname", user.getNickname());
    }

    // ✅ PUT /api/me/password 修改密码
    @PutMapping("/me/password")
    public Map<String, Object> updatePassword(@RequestBody UpdateAllRequest req) {
        UserEntity user = requireLogin();

        if (req.getOldPassword() == null || req.getNewPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "oldPassword / newPassword 不能为空");
        }
        if (req.getNewPassword().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "新密码至少 3 位");
        }

        // ✅ 校验旧密码
        if (!encoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "旧密码错误");
        }

        // ✅ 更新新密码（BCrypt）
        user.setPassword(encoder.encode(req.getNewPassword()));
        userRepository.save(user);

        return Map.of("ok", true);
    }

    // ✅ PUT /api/me/avatar 直接更新头像 URL（可选）
    @PutMapping("/me/avatar")
    public Map<String, Object> updateAvatar(@RequestBody UpdateAllRequest req) {
        UserEntity user = requireLogin();

        if (req.getAvatar() == null || req.getAvatar().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "avatar 不能为空");
        }

        user.setAvatar(req.getAvatar().trim());
        userRepository.save(user);

        return Map.of("ok", true, "avatar", user.getAvatar());
    }

    // ✅ PUT /api/me/avatar/file 上传头像文件
    @PutMapping(value = "/me/avatar/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> uploadAvatarFile(@RequestPart("file") MultipartFile file) {
        UserEntity user = requireLogin();

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file 不能为空");
        }

        try {
            // 1) 扩展名（可选）
            String ext = "";
            String original = file.getOriginalFilename();
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf("."));
            }
            // 2) 生成文件名
            String filename = UUID.randomUUID() + ext;
            // ✅ 3) 使用一定可写的目录（推荐 user.home 或 temp）
            Path dir = Paths.get(System.getProperty("user.home"), "uploads");
            Files.createDirectories(dir);
            Path target = dir.resolve(filename);
            // 4) 保存文件
            file.transferTo(target.toFile());
            // 5) 返回可访问 URL（注意：这个 URL 需要你配置静态映射）
            String url = "http://localhost:8080/uploads/" + filename;
            // 6) 写入数据库
            user.setAvatar(url);
            userRepository.save(user);

            return Map.of("ok", true, "avatar", url);

        } catch (Exception e) {
            e.printStackTrace(); // ✅ 让你在控制台看到真实原因
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "上传失败：" + e.getMessage());
        }
    }


    // ----------------- helper -----------------
    private UserEntity requireLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 注意：Spring Security 可能会放一个 "anonymousUser"
        if (auth == null || auth.getPrincipal() == null || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }

        Long userId;
        try {
            // JwtAuthFilter 里我们把 subject(userId) 放进 principal
            userId = Long.valueOf(auth.getPrincipal().toString());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户不存在"));
    }
}
