package com.example.mobileapp.controller;

import com.example.mobileapp.dto.AuthResponse;
import com.example.mobileapp.dto.LoginRequest;
import com.example.mobileapp.dto.RegisterRequest;
import com.example.mobileapp.dto.UpdateProfileRequest;
import com.example.mobileapp.model.User;
import com.example.mobileapp.repository.UserRepository;
import com.example.mobileapp.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 记录请求信息用于调试
            System.out.println("注册请求: " + request.getUsername() + ", " + request.getEmail());
            
            // 检查用户名是否已存在
            if (userRepository.existsByUsername(request.getUsername())) {
                response.put("success", false);
                response.put("message", "用户名已存在");
                return ResponseEntity.badRequest().body(response);
            }

            // 检查邮箱是否已存在
            if (userRepository.existsByEmail(request.getEmail())) {
                response.put("success", false);
                response.put("message", "邮箱已被注册");
                return ResponseEntity.badRequest().body(response);
            }

            // 创建新用户
            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            
            // 处理可选字段，如果为空字符串则设置为null
            if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
                user.setPhoneNumber(request.getPhoneNumber().trim());
            }
            
            if (request.getNickname() != null && !request.getNickname().trim().isEmpty()) {
                user.setNickname(request.getNickname().trim());
            }
            
            user.setRole(User.Role.USER);
            
            userRepository.save(user);

            // 生成JWT令牌
            String token = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            response.put("success", true);
            response.put("message", "注册成功");
            response.put("token", token);
            response.put("refreshToken", refreshToken);
            response.put("user", createUserResponse(user));

        } catch (Exception e) {
            System.err.println("注册失败: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "注册失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新最后登录时间
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);

            // 生成JWT令牌
            String token = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", token);
            response.put("refreshToken", refreshToken);
            response.put("user", createUserResponse(user));

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "登录失败：用户名或密码错误");
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null) {
                response.put("success", false);
                response.put("message", "刷新令牌不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            String username = jwtService.extractUsername(refreshToken);
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            if (jwtService.isTokenValid(refreshToken, user)) {
                String newToken = jwtService.generateToken(user);
                String newRefreshToken = jwtService.generateRefreshToken(user);

                response.put("success", true);
                response.put("token", newToken);
                response.put("refreshToken", newRefreshToken);
            } else {
                response.put("success", false);
                response.put("message", "刷新令牌已过期");
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "刷新令牌失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "未认证");
                return ResponseEntity.status(401).body(response);
            }

            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            response.put("success", true);
            response.put("user", createUserResponse(user));

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取用户信息失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "未认证");
                return ResponseEntity.status(401).body(response);
            }

            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新昵称
            if (request.getNickname() != null) {
                if (request.getNickname().trim().isEmpty()) {
                    user.setNickname(null);
                } else {
                    user.setNickname(request.getNickname().trim());
                }
            }

            // 更新手机号
            if (request.getPhoneNumber() != null) {
                if (request.getPhoneNumber().trim().isEmpty()) {
                    user.setPhoneNumber(null);
                } else {
                    user.setPhoneNumber(request.getPhoneNumber().trim());
                }
            }

            userRepository.save(user);

            response.put("success", true);
            response.put("message", "个人信息更新成功");
            response.put("user", createUserResponse(user));

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新个人信息失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> createUserResponse(User user) {
        Map<String, Object> userResponse = new HashMap<>();
        userResponse.put("id", user.getId());
        userResponse.put("username", user.getUsername());
        userResponse.put("email", user.getEmail());
        userResponse.put("phoneNumber", user.getPhoneNumber());
        userResponse.put("nickname", user.getNickname());
        userResponse.put("role", user.getRole());
        userResponse.put("createdAt", user.getCreatedAt());
        userResponse.put("lastLoginAt", user.getLastLoginAt());
        return userResponse;
    }
}