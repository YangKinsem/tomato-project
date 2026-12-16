package com.clock.tomato.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 专注记录查询参数DTO
 */
public class RecordQueryDTO {
    @Schema(description = "开始日期，格式YYYY-MM-DD")
    private String startDate;
    @Schema(description = "结束日期，格式YYYY-MM-DD")
    private String endDate;
    @Schema(description = "标签ID")
    private Integer tagId;
    @Schema(description = "事项ID")
    private Integer taskId;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "页码，默认1")
    private Integer page = 1;
    @Schema(description = "每页条数，默认20")
    private Integer limit = 20;

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public Integer getTagId() { return tagId; }
    public void setTagId(Integer tagId) { this.tagId = tagId; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
} 