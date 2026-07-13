package com.example.mobileapp.service;

import com.example.mobileapp.model.DrinkingSession;
import com.example.mobileapp.model.AlcoholTypeDict;
import com.example.mobileapp.model.FriendCategoryDict;
import com.example.mobileapp.model.User;
import com.example.mobileapp.repository.DrinkingSessionRepository;
import com.example.mobileapp.repository.AlcoholTypeDictRepository;
import com.example.mobileapp.repository.FriendCategoryDictRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DrinkingSessionService {
    
    @Autowired
    private DrinkingSessionRepository drinkingSessionRepository;
    
    @Autowired
    private AlcoholTypeDictRepository alcoholTypeDictRepository;
    
    @Autowired
    private FriendCategoryDictRepository friendCategoryDictRepository;
    
    /**
     * 创建新的喝酒会话
     */
    public DrinkingSession createSession(String sessionId, Map<String, Object> sessionData, User user) {
        DrinkingSession session = new DrinkingSession();
        session.setSessionId(sessionId);
        session.setUser(user);
        session.setStartTime(LocalDateTime.now());
        session.setActive(true);
        
        // 设置会话数据
        updateSessionFromData(session, sessionData);
        
        return drinkingSessionRepository.save(session);
    }
    
    /**
     * 结束喝酒会话（按用户过滤）
     */
    public DrinkingSession endSession(String sessionId, Long userId) {
        Optional<DrinkingSession> optionalSession = drinkingSessionRepository.findBySessionIdAndUserId(sessionId, userId);
        if (optionalSession.isPresent()) {
            DrinkingSession session = optionalSession.get();
            session.setActive(false);
            session.setEndTime(LocalDateTime.now());
            return drinkingSessionRepository.save(session);
        }
        return null;
    }
    
    /**
     * 结束喝酒会话（管理员用）
     */
    public DrinkingSession endSession(String sessionId) {
        Optional<DrinkingSession> optionalSession = drinkingSessionRepository.findBySessionId(sessionId);
        if (optionalSession.isPresent()) {
            DrinkingSession session = optionalSession.get();
            session.setActive(false);
            session.setEndTime(LocalDateTime.now());
            return drinkingSessionRepository.save(session);
        }
        return null;
    }
    
    /**
     * 根据会话ID获取会话（按用户过滤）
     */
    public Optional<DrinkingSession> getSessionBySessionId(String sessionId, Long userId) {
        return drinkingSessionRepository.findBySessionIdAndUserId(sessionId, userId);
    }
    
    /**
     * 根据会话ID获取会话（管理员用）
     */
    public Optional<DrinkingSession> getSessionBySessionId(String sessionId) {
        return drinkingSessionRepository.findBySessionId(sessionId);
    }
    
    /**
     * 获取所有历史记录（已结束的会话）（按用户过滤）
     */
    public List<DrinkingSession> getHistoryRecords(Long userId) {
        return drinkingSessionRepository.findByIsActiveFalseAndUserIdOrderByStartTimeDesc(userId);
    }
    
    /**
     * 获取所有历史记录（已结束的会话）（管理员用）
     */
    public List<DrinkingSession> getHistoryRecords() {
        return drinkingSessionRepository.findByIsActiveFalseOrderByStartTimeDesc();
    }
    
    /**
     * 获取活动中的会话（按用户过滤）
     */
    public List<DrinkingSession> getActiveSessions(Long userId) {
        return drinkingSessionRepository.findByIsActiveTrueAndUserId(userId);
    }
    
    /**
     * 获取活动中的会话（管理员用）
     */
    public List<DrinkingSession> getActiveSessions() {
        return drinkingSessionRepository.findByIsActiveTrue();
    }
    
    /**
     * 转换DrinkingSession为Map格式（用于API返回）
     */
    public Map<String, Object> convertSessionToMap(DrinkingSession session) {
        Map<String, Object> result = new HashMap<>();
        
        result.put("id", session.getId());
        result.put("sessionId", session.getSessionId());
        result.put("startTime", session.getStartTime() != null ? session.getStartTime().toString() : null);
        result.put("endTime", session.getEndTime() != null ? session.getEndTime().toString() : null);
        result.put("companions", session.getCompanions());
        result.put("emergencyContact", session.getEmergencyContact());
        result.put("emergencyPhone", session.getEmergencyPhone());
        result.put("friendCategory", session.getFriendCategory());
        result.put("selectedAlcoholTypes", session.getSelectedAlcoholTypes());
        result.put("startLocation", session.getStartLocation());
        result.put("tomorrowTasks", session.getTomorrowTasks());
        result.put("recordAudio", session.isRecordAudio());
        result.put("sendSmsToEscort", session.isSendSmsToEscort());
        result.put("isActive", session.isActive());
        result.put("endReminderTime", session.getEndReminderTime() != null ? session.getEndReminderTime().toString() : null);
        
        // 设置酒类类型数组，兼容前端显示
        List<String> alcoholTypes = session.getSelectedAlcoholTypes();
        if (alcoholTypes != null && !alcoholTypes.isEmpty()) {
            // 去重处理，保持原有顺序
            Set<String> uniqueTypes = new LinkedHashSet<>(alcoholTypes);
            List<String> distinctTypes = new ArrayList<>(uniqueTypes);
            
            result.put("alcoholTypes", distinctTypes);  // 返回去重后的数组供前端使用
            result.put("alcoholType", distinctTypes.get(0));  // 保持向后兼容
            result.put("selectedAlcoholTypes", distinctTypes);  // 也去重selectedAlcoholTypes
        } else {
            result.put("alcoholTypes", new ArrayList<String>());  // 空数组
            result.put("alcoholType", "未知");
            result.put("selectedAlcoholTypes", new ArrayList<String>());  // 空数组
        }
        
        // 设置状态
        result.put("status", session.isActive() ? "active" : "completed");
        
        // 设置地点和备注
        result.put("location", session.getStartLocation());
        result.put("notes", session.getTomorrowTasks());
        
        return result;
    }
    
    /**
     * 获取朋友类别列表
     */
    public List<String> getFriendCategories() {
        List<FriendCategoryDict> categories = friendCategoryDictRepository.findByIsActiveTrueOrderBySortOrder();
        return categories.stream()
                .map(FriendCategoryDict::getCategoryName)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取酒类类型列表
     */
    public List<String> getAlcoholTypes() {
        List<AlcoholTypeDict> types = alcoholTypeDictRepository.findByIsActiveTrueOrderBySortOrder();
        return types.stream()
                .map(AlcoholTypeDict::getTypeName)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取朋友类别详细信息
     */
    public List<FriendCategoryDict> getFriendCategoryDetails() {
        return friendCategoryDictRepository.findByIsActiveTrueOrderBySortOrder();
    }
    
    /**
     * 获取酒类类型详细信息
     */
    public List<AlcoholTypeDict> getAlcoholTypeDetails() {
        return alcoholTypeDictRepository.findByIsActiveTrueOrderBySortOrder();
    }
    
    /**
     * 统计信息（按用户过滤）
     */
    public Map<String, Object> getStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        long totalSessions = drinkingSessionRepository.countByIsActiveTrueAndUserId(userId) + 
                            drinkingSessionRepository.countByIsActiveFalseAndUserId(userId);
        stats.put("totalSessions", totalSessions);
        stats.put("activeSessions", drinkingSessionRepository.countByIsActiveTrueAndUserId(userId));
        stats.put("completedSessions", drinkingSessionRepository.countByIsActiveFalseAndUserId(userId));
        return stats;
    }
    
    /**
     * 统计信息（管理员用）
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", drinkingSessionRepository.count());
        stats.put("activeSessions", drinkingSessionRepository.countByIsActiveTrue());
        stats.put("completedSessions", drinkingSessionRepository.countByIsActiveFalse());
        return stats;
    }
    
    /**
     * 检查会话ID是否已存在（按用户过滤）
     */
    public boolean isSessionIdExists(String sessionId, Long userId) {
        return drinkingSessionRepository.existsBySessionIdAndUserId(sessionId, userId);
    }
    
    /**
     * 检查会话ID是否已存在（管理员用）
     */
    public boolean isSessionIdExists(String sessionId) {
        return drinkingSessionRepository.existsBySessionId(sessionId);
    }
    
    /**
     * 生成唯一的会话ID
     */
    public String generateUniqueSessionId() {
        String sessionId;
        do {
            sessionId = UUID.randomUUID().toString();
        } while (isSessionIdExists(sessionId));
        return sessionId;
    }
    
    /**
     * 从Map数据更新会话信息
     */
    private void updateSessionFromData(DrinkingSession session, Map<String, Object> data) {
        if (data.get("companions") instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> companionsList = (List<String>) data.get("companions");
            session.setCompanions(new HashSet<>(companionsList));
        }
        
        if (data.get("endReminderTime") != null) {
            // 这里可能需要根据前端传递的时间格式进行转换
            // 暂时保存为字符串，实际项目中需要解析为LocalDateTime
            // session.setEndReminderTime(parseDateTime(data.get("endReminderTime").toString()));
        }
        
        if (data.get("sendSmsToEscort") != null) {
            session.setSendSmsToEscort(Boolean.TRUE.equals(data.get("sendSmsToEscort")));
        }
        
        if (data.get("emergencyContact") != null) {
            session.setEmergencyContact(data.get("emergencyContact").toString());
        }
        
        if (data.get("emergencyPhone") != null) {
            session.setEmergencyPhone(data.get("emergencyPhone").toString());
        }
        
        if (data.get("friendCategory") != null) {
            session.setFriendCategory(data.get("friendCategory").toString());
        }
        
        if (data.get("selectedAlcoholTypes") instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> alcoholTypes = (List<String>) data.get("selectedAlcoholTypes");
            session.setSelectedAlcoholTypes(alcoholTypes);
        }
        
        if (data.get("recordAudio") != null) {
            session.setRecordAudio(Boolean.TRUE.equals(data.get("recordAudio")));
        }
        
        if (data.get("tomorrowTasks") != null) {
            session.setTomorrowTasks(data.get("tomorrowTasks").toString());
        }
        
        if (data.get("startLocation") != null) {
            session.setStartLocation(data.get("startLocation").toString());
        }
    }
}