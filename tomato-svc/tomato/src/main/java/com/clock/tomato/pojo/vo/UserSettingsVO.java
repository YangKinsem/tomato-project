package com.clock.tomato.pojo.vo;

/**
 * 用户设置VO
 */
public class UserSettingsVO {
    
    private String theme;
    private Boolean darkMode;
    private String fontSize;
    private Boolean sound;
    private String language;
    
    // 构造函数
    public UserSettingsVO() {}
    
    public UserSettingsVO(String theme, Boolean darkMode, String fontSize, Boolean sound, String language) {
        this.theme = theme;
        this.darkMode = darkMode;
        this.fontSize = fontSize;
        this.sound = sound;
        this.language = language;
    }
    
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