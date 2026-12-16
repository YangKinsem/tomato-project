package com.clock.tomato.pojo.vo;

import java.time.LocalDateTime;

/**
 * 时长预设响应VO
 */
public class DurationResponseVO {
    private Long id;
    private Integer duration;
    private Integer isDefault;
    private Integer isFrequent;
    private LocalDateTime createdTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getIsFrequent() {
        return isFrequent;
    }

    public void setIsFrequent(Integer isFrequent) {
        this.isFrequent = isFrequent;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
} 