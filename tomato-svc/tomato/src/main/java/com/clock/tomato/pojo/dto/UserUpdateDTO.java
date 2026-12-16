package com.clock.tomato.pojo.dto;

import jakarta.validation.constraints.Size;

/**
 * 用户信息更新DTO
 */
public class UserUpdateDTO {
    
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    private String username;
    
    private String avatar;
    
    // 构造函数
    public UserUpdateDTO() {}
    
    public UserUpdateDTO(String username, String avatar) {
        this.username = username;
        this.avatar = avatar;
    }
    
    // Getter和Setter方法
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
} 