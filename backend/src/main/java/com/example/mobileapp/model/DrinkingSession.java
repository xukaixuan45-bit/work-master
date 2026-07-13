package com.example.mobileapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "drinking_sessions")
public class DrinkingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String sessionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ElementCollection
    @CollectionTable(name = "session_companions", joinColumns = @JoinColumn(name = "session_id"))
    @Column(name = "companion_name")
    private Set<String> companions; // 同喝的人
    
    @Column(name = "end_reminder_time")
    private LocalDateTime endReminderTime; // 结束提醒时间

    @Column(name = "send_sms_to_escort")
    private boolean sendSmsToEscort; // 结束是否发短信给紧急联系人
    
    @Column(name = "emergency_contact")
    private String emergencyContact; // 紧急联系人
    
    @Column(name = "emergency_phone")
    private String emergencyPhone; // 紧急联系人电话
    
    @Column(name = "friend_category")
    private String friendCategory; // 朋友类别
    
    @ElementCollection
    @CollectionTable(name = "session_alcohol_types", joinColumns = @JoinColumn(name = "session_id"))
    @Column(name = "alcohol_type")
    private List<String> selectedAlcoholTypes; // 酒类别(多选)
    
    @Column(name = "record_audio")
    private boolean recordAudio; // 是否全程录音
    
    @Column(name = "tomorrow_tasks", columnDefinition = "TEXT")
    private String tomorrowTasks; // 明天重要事项
    
    @Column(name = "start_location")
    private String startLocation; // 开始喝酒位置
    
    @Column(name = "start_time")
    private LocalDateTime startTime; // 开始时间
    
    @Column(name = "end_time")
    private LocalDateTime endTime; // 结束时间
    
    @Column(name = "is_active")
    private boolean isActive; // 是否进行中

    // 构造函数
    public DrinkingSession() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Set<String> getCompanions() { return companions; }
    public void setCompanions(Set<String> companions) { this.companions = companions; }

    public LocalDateTime getEndReminderTime() { return endReminderTime; }
    public void setEndReminderTime(LocalDateTime endReminderTime) { this.endReminderTime = endReminderTime; }

    public boolean isSendSmsToEscort() { return sendSmsToEscort; }
    public void setSendSmsToEscort(boolean sendSmsToEscort) { this.sendSmsToEscort = sendSmsToEscort; }

    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }

    public String getFriendCategory() { return friendCategory; }
    public void setFriendCategory(String friendCategory) { this.friendCategory = friendCategory; }

    public List<String> getSelectedAlcoholTypes() { return selectedAlcoholTypes; }
    public void setSelectedAlcoholTypes(List<String> selectedAlcoholTypes) { this.selectedAlcoholTypes = selectedAlcoholTypes; }

    public boolean isRecordAudio() { return recordAudio; }
    public void setRecordAudio(boolean recordAudio) { this.recordAudio = recordAudio; }

    public String getTomorrowTasks() { return tomorrowTasks; }
    public void setTomorrowTasks(String tomorrowTasks) { this.tomorrowTasks = tomorrowTasks; }

    public String getStartLocation() { return startLocation; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}