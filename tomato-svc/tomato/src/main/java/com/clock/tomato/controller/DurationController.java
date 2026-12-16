package com.clock.tomato.controller;

import com.clock.tomato.pojo.dto.DurationCreateDTO;
import com.clock.tomato.pojo.dto.DurationUpdateDTO;
import com.clock.tomato.pojo.vo.DurationResponseVO;
import com.clock.tomato.service.DurationService;
import com.clock.tomato.util.ApiResponse;
import com.clock.tomato.util.AuthUtils;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 时长管理接口
 */
@RestController
@RequestMapping("/durations")
public class DurationController {
    @Autowired
    private DurationService durationService;

    @Operation(summary = "获取时长预设列表")
    @GetMapping
    public ApiResponse<List<DurationResponseVO>> listDurations(
            @RequestParam(required = false) Integer isDefault,
            @RequestParam(required = false) Integer isFrequent) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(durationService.listDurations(userId, isDefault, isFrequent));
    }

    @Operation(summary = "创建时长预设")
    @PostMapping
    public ApiResponse<DurationResponseVO> createDuration(@RequestBody DurationCreateDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(durationService.createDuration(userId, dto));
    }

    @Operation(summary = "更新时长预设")
    @PutMapping("/{id}")
    public ApiResponse<DurationResponseVO> updateDuration(@PathVariable Long id, @RequestBody DurationUpdateDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        return ApiResponse.success(durationService.updateDuration(userId, id, dto));
    }

    @Operation(summary = "删除时长预设")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteDuration(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        durationService.deleteDuration(userId, id);
        return ApiResponse.success();
    }
}
