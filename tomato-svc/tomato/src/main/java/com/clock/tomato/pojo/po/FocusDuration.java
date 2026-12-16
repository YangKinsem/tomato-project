package com.clock.tomato.pojo.po;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 专注时长实体
 */
@Entity
@Table(name = "focus_durations")
public class FocusDuration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private Integer duration;

    @Column(name = "is_default", nullable = false)
    private Integer isDefault;

    @Column(name = "is_frequent", nullable = false)
    private Integer isFrequent;

    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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