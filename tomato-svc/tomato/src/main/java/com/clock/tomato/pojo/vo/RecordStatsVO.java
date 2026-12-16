package com.clock.tomato.pojo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 专注统计数据VO
 */
public class RecordStatsVO {
    @Schema(description = "总专注时长（分钟）")
    private Integer totalDuration;
    @Schema(description = "总专注次数")
    private Integer totalCount;
    @Schema(description = "完成次数")
    private Integer completedCount;
    @Schema(description = "中断次数")
    private Integer interruptedCount;
    @Schema(description = "标签分布")
    private List<TagDistribution> tagDistribution;
    @Schema(description = "按日期分组的数据")
    private List<DailyData> dailyData;

    public Integer getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Integer totalDuration) { this.totalDuration = totalDuration; }
    public Integer getTotalCount() { return totalCount; }
    public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }
    public Integer getCompletedCount() { return completedCount; }
    public void setCompletedCount(Integer completedCount) { this.completedCount = completedCount; }
    public Integer getInterruptedCount() { return interruptedCount; }
    public void setInterruptedCount(Integer interruptedCount) { this.interruptedCount = interruptedCount; }
    public List<TagDistribution> getTagDistribution() { return tagDistribution; }
    public void setTagDistribution(List<TagDistribution> tagDistribution) { this.tagDistribution = tagDistribution; }
    public List<DailyData> getDailyData() { return dailyData; }
    public void setDailyData(List<DailyData> dailyData) { this.dailyData = dailyData; }
    public static class TagDistribution {
        @Schema(description = "标签ID")
        private Integer tagId;
        @Schema(description = "标签名称")
        private String tagName;
        @Schema(description = "该标签下的专注时长（分钟）")
        private Integer duration;
        @Schema(description = "该标签下的专注次数")
        private Integer count;
        public Integer getTagId() { return tagId; }
        public void setTagId(Integer tagId) { this.tagId = tagId; }
        public String getTagName() { return tagName; }
        public void setTagName(String tagName) { this.tagName = tagName; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }
    public static class DailyData {
        @Schema(description = "日期，格式YYYY-MM-DD")
        private String date;
        @Schema(description = "当日专注时长（分钟）")
        private Integer duration;
        @Schema(description = "当日专注次数")
        private Integer count;
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public Integer getDuration() { return duration; }
        public void setDuration(Integer duration) { this.duration = duration; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }
} 