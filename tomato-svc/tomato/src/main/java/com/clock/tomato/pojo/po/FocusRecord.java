package com.clock.tomato.pojo.po;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 专注记录实体
 * 对应表：focus_records
 */
@Entity
@Table(name = "focus_records")
public class FocusRecord {
    /** 记录ID，主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 用户ID，外键 */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 标签ID，外键 */
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    /** 事项ID，外键，可为NULL */
    @Column(name = "task_id")
    private Long taskId;

    /** 计划时长（分钟） */
    @Column(name = "duration", nullable = false)
    private Integer duration;

    /** 实际专注时长（分钟） */
    @Column(name = "actual_duration", nullable = false)
    private Integer actualDuration;

    /** 开始时间 */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /** 结束时间 */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /** 状态，完成/中断/暂停 */
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    /** 创建时间 */
    @Column(name = "created_time", nullable = false)
    private LocalDateTime createdTime;

    // getter/setter 省略，可用IDE自动生成
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Integer getActualDuration() { return actualDuration; }
    public void setActualDuration(Integer actualDuration) { this.actualDuration = actualDuration; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }
} 