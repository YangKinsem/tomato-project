package com.clock.tomato.pojo.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 更新事项DTO
 */
public class TaskUpdateDTO {
    private String title;
    private String description;
    private Integer tagId;
    private Integer targetDuration;
    private Integer completedDuration;
    private LocalDate dueDate;
    private LocalDateTime reminderTime;
    private String status;

    // Getter and Setter methods
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }

    public Integer getTargetDuration() {
        return targetDuration;
    }

    public void setTargetDuration(Integer targetDuration) {
        this.targetDuration = targetDuration;
    }

    public Integer getCompletedDuration() {
        return completedDuration;
    }

    public void setCompletedDuration(Integer completedDuration) {
        this.completedDuration = completedDuration;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalDateTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
} 