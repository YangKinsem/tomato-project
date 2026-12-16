package com.clock.tomato.controller;

import com.clock.tomato.service.TagService;
import com.clock.tomato.util.ApiResponse;
import com.clock.tomato.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import com.clock.tomato.pojo.dto.*;
import com.clock.tomato.pojo.vo.TagResponseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * 标签管理接口
 */
@Tag(name = "标签管理", description = "标签的增删改查接口")
@RestController
@RequestMapping("/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    @Operation(
        summary = "获取标签列表",
        description = "获取用户自定义标签和系统预设标签列表"
    )
    @GetMapping
    public ApiResponse<List<TagResponseVO>> listTags(
            @Parameter(description = "是否为系统预设标签，0-自定义，1-系统预设", required = false)
            @RequestParam(value = "is_default", required = false) Integer isDefault,
            @Parameter(description = "是否包含已删除标签", required = false)
            @RequestParam(value = "include_deleted", required = false, defaultValue = "false") Boolean includeDeleted
    ) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(tagService.listTags(userId, isDefault, includeDeleted));
    }

    @Operation(
        summary = "创建标签",
        description = "创建用户自定义标签"
    )
    @PostMapping
    public ApiResponse<TagResponseVO> createTag(
            @Valid @RequestBody TagCreateDTO dto
    ) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(tagService.createTag(userId, dto));
    }

    @Operation(
        summary = "更新标签",
        description = "更新用户自定义标签"
    )
    @PutMapping("/{id}")
    public ApiResponse<TagResponseVO> updateTag(
            @Parameter(description = "标签ID", required = true)
            @PathVariable("id") Long id,
            @Valid @RequestBody TagUpdateDTO dto
    ) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(tagService.updateTag(userId, id, dto));
    }

    @Operation(
        summary = "删除标签",
        description = "删除用户自定义标签（系统预设标签不可删除）"
    )
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTag(
            @Parameter(description = "标签ID", required = true)
            @PathVariable("id") Long id
    ) {
        Long userId = AuthUtils.getCurrentUserId();
        tagService.deleteTag(userId, id);
        return ApiResponse.success();
    }
}
