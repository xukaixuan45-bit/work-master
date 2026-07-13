package com.example.mobileapp.controller;

import com.example.mobileapp.model.DrinkingSession;
import com.example.mobileapp.model.User;
import com.example.mobileapp.repository.UserRepository;
import com.example.mobileapp.service.DrinkingSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class HelloController {

    @Autowired
    private DrinkingSessionService drinkingSessionService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("Hello from Spring Boot! 后端服务运行正常 🚀");
    }

    @GetMapping("/api/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "success");
        status.put("message", "手机应用后端API服务正常运行");
        status.put("timestamp", System.currentTimeMillis());
        status.put("version", "1.0.0");
        return ResponseEntity.ok(status);
    }

    @PostMapping("/api/user/info")
    public ResponseEntity<Map<String, Object>> saveUserInfo(@RequestBody Map<String, String> userInfo) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "用户信息保存成功");
        response.put("data", userInfo);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/test")
    public ResponseEntity<Map<String, Object>> testConnection() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "服务器连接正常");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        response.put("server", "Spring Boot Backend");
        System.out.println("收到网络连接测试请求");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/features")
    public ResponseEntity<Map<String, Object>> getFeatures() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        
        Map<String, String> features = new HashMap<>();
        features.put("frontend", "Vue 3 + Vite + Vant UI");
        features.put("backend", "Spring Boot + Java");
        features.put("architecture", "前后端分离");
        features.put("mobile", "移动端响应式设计");
        
        response.put("data", features);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/start-drinking-mode")
    public ResponseEntity<Map<String, Object>> startDrinkingMode(@RequestBody Map<String, Object> data, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "需要登录才能启动喝酒模式");
                return ResponseEntity.status(401).body(response);
            }
            
            // 获取当前用户
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String sessionId = drinkingSessionService.generateUniqueSessionId();
            DrinkingSession session = drinkingSessionService.createSession(sessionId, data, user);
            
            response.put("success", true);
            response.put("sessionId", sessionId);
            response.put("message", "喝酒模式已启动");
            response.put("startTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            // 如果开启录音，返回录音状态
            if (Boolean.TRUE.equals(data.get("recordAudio"))) {
                response.put("recordingStatus", "录音已开始");
            }
            
            System.out.println("用户 " + username + " 启动喝酒模式，会话ID: " + sessionId);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "启动失败：" + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/get-categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        Map<String, Object> response = new HashMap<>();
        
        List<String> friendCategories = drinkingSessionService.getFriendCategories();
        List<String> alcoholTypes = drinkingSessionService.getAlcoholTypes();
        
        response.put("success", true);
        response.put("friendCategories", friendCategories);
        response.put("alcoholTypes", alcoholTypes);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/end-drinking-mode/{sessionId}")
    public ResponseEntity<Map<String, Object>> endDrinkingMode(@PathVariable String sessionId, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "需要登录才能结束喝酒模式");
                return ResponseEntity.status(401).body(response);
            }
            
            // 获取当前用户
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            DrinkingSession session = drinkingSessionService.endSession(sessionId, user.getId());
            if (session == null) {
                response.put("success", false);
                response.put("message", "会话不存在或没有权限访问");
                return ResponseEntity.ok(response);
            }
            
            response.put("success", true);
            response.put("message", "喝酒模式已结束");
            response.put("endTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            // 如果设置了发送短信给紧急联系人
            if (session.isSendSmsToEscort()) {
                String emergencyContact = session.getEmergencyContact();
                String emergencyPhone = session.getEmergencyPhone();
                if (emergencyContact != null && !emergencyContact.isEmpty() && 
                    emergencyPhone != null && !emergencyPhone.isEmpty()) {
                    // 这里可以集成短信API发送通知
                    System.out.println("发送短信给 " + emergencyContact + " (" + emergencyPhone + "): 喝酒结束，请来接我");
                }
            }
            
            // 返回明天重要事项提醒
            String tomorrowTasks = session.getTomorrowTasks();
            if (tomorrowTasks != null && !tomorrowTasks.isEmpty()) {
                response.put("tomorrowReminder", "明天重要事项：" + tomorrowTasks);
            }
            
            System.out.println("用户 " + username + " 结束喝酒模式，会话ID: " + sessionId);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "结束失败：" + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/drinking-session/{sessionId}")
    public ResponseEntity<Map<String, Object>> getDrinkingSession(@PathVariable String sessionId, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "需要登录才能查看会话信息");
                return ResponseEntity.status(401).body(response);
            }
            
            // 获取当前用户
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Optional<DrinkingSession> optionalSession = drinkingSessionService.getSessionBySessionId(sessionId, user.getId());
            if (!optionalSession.isPresent()) {
                response.put("success", false);
                response.put("message", "会话不存在或没有权限访问");
                return ResponseEntity.ok(response);
            }
            
            DrinkingSession session = optionalSession.get();
            response.put("success", true);
            response.putAll(drinkingSessionService.convertSessionToMap(session));
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取失败：" + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/drinking-records")
    public ResponseEntity<Map<String, Object>> getDrinkingRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "需要登录才能查看喝酒记录");
                return ResponseEntity.status(401).body(response);
            }
            
            System.out.println("用户 " + authentication.getName() + " 请求喝酒记录，第 " + page + " 页，每页 " + pageSize + " 条");
            
            // 获取当前用户
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 获取所有历史记录
            List<DrinkingSession> allSessions = drinkingSessionService.getHistoryRecords(user.getId());
            
            // 计算分页信息
            int totalRecords = allSessions.size();
            int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
            
            // 确保页码有效
            if (page < 1) page = 1;
            if (page > totalPages && totalPages > 0) page = totalPages;
            
            // 计算起始和结束索引
            int startIndex = (page - 1) * pageSize;
            int endIndex = Math.min(startIndex + pageSize, totalRecords);
            
            // 获取当前页的数据
            List<DrinkingSession> pageSessions = allSessions.subList(startIndex, endIndex);
            List<Map<String, Object>> records = new ArrayList<>();
            
            for (DrinkingSession session : pageSessions) {
                records.add(drinkingSessionService.convertSessionToMap(session));
            }
            
            response.put("success", true);
            response.put("records", records);
            response.put("total", totalRecords);
            response.put("page", page);
            response.put("pageSize", pageSize);
            response.put("totalPages", totalPages);
            response.put("hasNext", page < totalPages);
            response.put("hasPrevious", page > 1);
            
            System.out.println("返回第 " + page + " 页记录，共 " + records.size() + " 条，总记录数: " + totalRecords);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取记录失败：" + e.getMessage());
            System.err.println("获取喝酒记录失败: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查认证状态
            if (authentication == null || !authentication.isAuthenticated()) {
                response.put("success", false);
                response.put("message", "需要登录才能查看统计信息");
                return ResponseEntity.status(401).body(response);
            }
            
            // 获取当前用户
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Map<String, Object> stats = drinkingSessionService.getStatistics(user.getId());
            response.put("success", true);
            response.put("data", stats);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计失败：" + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
}