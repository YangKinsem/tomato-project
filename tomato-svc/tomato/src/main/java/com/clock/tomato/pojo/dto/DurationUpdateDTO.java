package com.clock.tomato.pojo.dto;

/**
 * 更新时长预设DTO
 */
public class DurationUpdateDTO {
    /** 是否为常用时长，0-否，1-是，必填 */
    private Integer isFrequent;

    public Integer getIsFrequent() {
        return isFrequent;
    }

    public void setIsFrequent(Integer isFrequent) {
        this.isFrequent = isFrequent;
    }
} 