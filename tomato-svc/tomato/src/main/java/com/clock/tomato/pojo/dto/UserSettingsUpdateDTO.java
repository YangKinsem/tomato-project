package com.clock.tomato.pojo.dto;

/**
 * 用户设置更新DTO
 */
public class UserSettingsUpdateDTO {
    
    private String theme;
    private Boolean darkMode;
    private String fontSize;
    private Boolean sound;
    private String language;
    
    // 构造函数
    public UserSettingsUpdateDTO() {}
    
    // Getter和Setter方法
    public String getTheme() {
        return theme;
    }
    
    public void setTheme(String theme) {
        this.theme = theme;
    }
    
    public Boolean getDarkMode() {
        return darkMode;
    }
    
    public void setDarkMode(Boolean darkMode) {
        this.darkMode = darkMode;
    }
    
    public String getFontSize() {
        return fontSize;
    }
    
    public void setFontSize(String fontSize) {
        this.fontSize = fontSize;
    }
    
    public Boolean getSound() {
        return sound;
    }
    
    public void setSound(Boolean sound) {
        this.sound = sound;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public void setLanguage(String language) {
        this.language = language;
    }
} 