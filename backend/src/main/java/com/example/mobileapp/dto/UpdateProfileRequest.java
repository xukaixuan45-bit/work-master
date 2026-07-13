package com.example.mobileapp.dto;

import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {
    
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;
    
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String phoneNumber;
    
    public UpdateProfileRequest() {}
    
    public UpdateProfileRequest(String nickname, String phoneNumber) {
        this.nickname = nickname;
        this.phoneNumber = phoneNumber;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}