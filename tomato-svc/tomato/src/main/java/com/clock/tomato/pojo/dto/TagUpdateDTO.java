package com.clock.tomato.pojo.dto;

import jakarta.validation.constraints.Size;

/**
 * 更新标签DTO
 */
public class TagUpdateDTO {
    @Size(min = 1, max = 50, message = "标签名称长度为1-50个字符")
    private String name;

    // 颜色可选，但如果有值，建议校验格式（如HEX），这里只做非空校验示例
    private String color;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
} 