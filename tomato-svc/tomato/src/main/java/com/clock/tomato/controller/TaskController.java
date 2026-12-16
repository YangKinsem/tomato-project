package com.clock.tomato.controller;

import com.clock.tomato.pojo.dto.TaskCreateDTO;
import com.clock.tomato.pojo.dto.TaskQueryDTO;
import com.clock.tomato.pojo.dto.TaskUpdateDTO;
import com.clock.tomato.pojo.vo.TaskResponseVO;
import com.clock.tomato.service.TaskService;
import com.clock.tomato.util.ApiResponse;
import com.clock.tomato.util.AuthUtils;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * 事项管理接口
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Resource
    private TaskService taskService;

    @GetMapping
    public ApiResponse<Page<TaskResponseVO>> listTasks(TaskQueryDTO queryDTO) {
        Long userId = AuthUtils.getCurrentUserId();
        Page<TaskResponseVO> page = taskService.listTasks(userId, queryDTO);
        return ApiResponse.success(page);
    }

    @PostMapping
    public ApiResponse<TaskResponseVO> createTask(@RequestBody TaskCreateDTO createDTO) {
        Long userId = AuthUtils.getCurrentUserId();
        TaskResponseVO vo = taskService.createTask(userId, createDTO);
        return ApiResponse.success(vo);
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskResponseVO> updateTask(@PathVariable Long id, @RequestBody TaskUpdateDTO updateDTO) {
        Long userId = AuthUtils.getCurrentUserId();
        TaskResponseVO vo = taskService.updateTask(userId, id, updateDTO);
        return ApiResponse.success(vo);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        taskService.deleteTask(userId, id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/archive")
    public ApiResponse<TaskResponseVO> archiveTask(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        TaskResponseVO vo = taskService.archiveTask(userId, id);
        return ApiResponse.success(vo);
    }
}
