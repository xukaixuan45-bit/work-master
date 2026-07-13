package com.example.mobileapp.repository;

import com.example.mobileapp.model.DrinkingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DrinkingSessionRepository extends JpaRepository<DrinkingSession, Long> {
    
    /**
     * 根据会话ID查找会话
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.sessionId = :sessionId AND ds.user.id = :userId")
    Optional<DrinkingSession> findBySessionIdAndUserId(@Param("sessionId") String sessionId, @Param("userId") Long userId);
    
    /**
     * 根据会话ID查找会话（管理员用）
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.sessionId = :sessionId")
    Optional<DrinkingSession> findBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 查找所有活动中的会话（按用户过滤）
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.isActive = true AND ds.user.id = :userId")
    List<DrinkingSession> findByIsActiveTrueAndUserId(@Param("userId") Long userId);
    
    /**
     * 查找所有活动中的会话（管理员用）
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.isActive = true")
    List<DrinkingSession> findByIsActiveTrue();
    
    /**
     * 查找所有已结束的会话（历史记录）（按用户过滤）
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.isActive = false AND ds.user.id = :userId " +
           "ORDER BY ds.startTime DESC")
    List<DrinkingSession> findByIsActiveFalseAndUserIdOrderByStartTimeDesc(@Param("userId") Long userId);
    
    /**
     * 查找所有已结束的会话（历史记录）（管理员用）
     */
    @Query("SELECT DISTINCT ds FROM DrinkingSession ds " +
           "LEFT JOIN FETCH ds.selectedAlcoholTypes " +
           "LEFT JOIN FETCH ds.companions " +
           "WHERE ds.isActive = false " +
           "ORDER BY ds.startTime DESC")
    List<DrinkingSession> findByIsActiveFalseOrderByStartTimeDesc();
    
    /**
     * 根据时间范围查找会话
     */
    @Query("SELECT ds FROM DrinkingSession ds WHERE ds.startTime BETWEEN :startTime AND :endTime ORDER BY ds.startTime DESC")
    List<DrinkingSession> findByStartTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据朋友类别查找会话
     */
    List<DrinkingSession> findByFriendCategory(String friendCategory);
    
    /**
     * 统计活动会话数量（按用户过滤）
     */
    long countByIsActiveTrueAndUserId(Long userId);
    
    /**
     * 统计活动会话数量（管理员用）
     */
    long countByIsActiveTrue();
    
    /**
     * 统计历史会话数量（按用户过滤）
     */
    long countByIsActiveFalseAndUserId(Long userId);
    
    /**
     * 统计历史会话数量（管理员用）
     */
    long countByIsActiveFalse();
    
    /**
     * 查找最近的会话记录
     */
    @Query("SELECT ds FROM DrinkingSession ds ORDER BY ds.startTime DESC")
    List<DrinkingSession> findRecentSessions();
    
    /**
     * 根据紧急联系人查找会话
     */
    List<DrinkingSession> findByEmergencyContact(String emergencyContact);
    
    /**
     * 检查会话ID是否已存在（按用户过滤）
     */
    boolean existsBySessionIdAndUserId(String sessionId, Long userId);
    
    /**
     * 检查会话ID是否已存在（管理员用）
     */
    boolean existsBySessionId(String sessionId);
    
    /**
     * 查找今天的会话记录（按用户过滤）
     */
    @Query("SELECT ds FROM DrinkingSession ds WHERE DATE(ds.startTime) = CURRENT_DATE AND ds.user.id = :userId ORDER BY ds.startTime DESC")
    List<DrinkingSession> findTodaySessionsByUserId(@Param("userId") Long userId);
    
    /**
     * 查找今天的会话记录（管理员用）
     */
    @Query("SELECT ds FROM DrinkingSession ds WHERE DATE(ds.startTime) = CURRENT_DATE ORDER BY ds.startTime DESC")
    List<DrinkingSession> findTodaySessions();
    
    /**
     * 根据开始位置模糊查找
     */
    List<DrinkingSession> findByStartLocationContaining(String location);
}