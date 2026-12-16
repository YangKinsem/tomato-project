package com.clock.tomato.pojo.dto;

/**
 * 创建时长预设DTO
 */
public class DurationCreateDTO {
    /** 时长（分钟），必填，范围5-180 */
    private Integer duration;
    /** 是否为常用时长，0-否，1-是，必填 */
    private Integer isFrequent;

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getIsFrequent() {
        return isFrequent;
    }

    public void setIsFrequent(Integer isFrequent) {
        this.isFrequent = isFrequent;
    }
} 