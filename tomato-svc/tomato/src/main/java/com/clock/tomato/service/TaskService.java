package com.clock.tomato.service;

import com.clock.tomato.pojo.dto.TaskCreateDTO;
import com.clock.tomato.pojo.dto.TaskQueryDTO;
import com.clock.tomato.pojo.dto.TaskUpdateDTO;
import com.clock.tomato.pojo.vo.TaskResponseVO;
import org.springframework.data.domain.Page;

public interface TaskService {
    Page<TaskResponseVO> listTasks(Long userId, TaskQueryDTO queryDTO);
    TaskResponseVO createTask(Long userId, TaskCreateDTO createDTO);
    TaskResponseVO updateTask(Long userId, Long taskId, TaskUpdateDTO updateDTO);
    void deleteTask(Long userId, Long taskId);
    TaskResponseVO archiveTask(Long userId, Long taskId);
}
