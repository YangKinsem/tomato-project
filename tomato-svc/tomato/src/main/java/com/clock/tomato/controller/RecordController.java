package com.clock.tomato.controller;

import com.clock.tomato.pojo.dto.RecordCreateDTO;
import com.clock.tomato.pojo.vo.RecordResponseVO;
import com.clock.tomato.service.RecordService;
import com.clock.tomato.util.ApiResponse;
import com.clock.tomato.util.AuthUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 专注记录接口
 */
@RestController
@RequestMapping("/records")
@Tag(name = "专注记录接口")
public class RecordController {
    @Autowired
    private RecordService recordService;

    @Operation(summary = "创建专注记录")
    @PostMapping
    public ApiResponse<RecordResponseVO> createRecord(@RequestBody @Valid RecordCreateDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        RecordResponseVO vo = recordService.createRecord(userId, dto);
        return ApiResponse.success(vo);
    }

    @Operation(summary = "获取专注记录列表")
    @GetMapping
    public ApiResponse<?> listRecords(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer tagId,
            @RequestParam(required = false) Integer taskId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {
        Long userId = AuthUtils.getCurrentUserId();
        com.clock.tomato.pojo.dto.RecordQueryDTO query = new com.clock.tomato.pojo.dto.RecordQueryDTO();
        query.setStartDate(startDate);
        query.setEndDate(endDate);
        query.setTagId(tagId);
        query.setTaskId(taskId);
        query.setStatus(status);
        query.setPage(page);
        query.setLimit(limit);
        var voPage = recordService.listRecords(userId, query);
        return ApiResponse.success(voPage);
    }

    @Operation(summary = "获取专注统计数据")
    @GetMapping("/stats")
    public ApiResponse<?> getStats(@RequestParam String type,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        Long userId = AuthUtils.getCurrentUserId();
        var vo = recordService.getStats(userId, type, startDate, endDate);
        return ApiResponse.success(vo);
    }
}
