package com.clock.tomato.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * 创建专注记录请求DTO
 */
public class RecordCreateDTO {
    @Schema(description = "标签ID", required = true)
    private Integer tagId;

    @Schema(description = "事项ID，可选")
    private Integer taskId;

    @Schema(description = "计划时长（分钟）", required = true)
    private Integer duration;

    @Schema(description = "实际专注时长（分钟）", required = true)
    private Integer actualDuration;

    @Schema(description = "开始时间，ISO8601格式", required = true)
    private LocalDateTime startTime;

    @Schema(description = "结束时间，ISO8601格式", required = true)
    private LocalDateTime endTime;

    @Schema(description = "状态", required = true, example = "completed")
    private String status;

    public Integer getTagId() { return tagId; }
    public void setTagId(Integer tagId) { this.tagId = tagId; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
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
} 