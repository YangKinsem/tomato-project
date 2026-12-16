package com.clock.tomato.service.impl;

import com.clock.tomato.pojo.dto.TaskCreateDTO;
import com.clock.tomato.pojo.dto.TaskQueryDTO;
import com.clock.tomato.pojo.dto.TaskUpdateDTO;
import com.clock.tomato.pojo.po.FocusTask;
import com.clock.tomato.pojo.vo.TaskResponseVO;
import com.clock.tomato.repository.FocusTaskRepository;
import com.clock.tomato.service.TaskService;
import com.clock.tomato.exception.CustomException;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 事项服务实现
 */
@Service
public class TaskServiceImpl implements TaskService {

    @Resource
    private FocusTaskRepository taskRepository;

    @Autowired
    private MessageSource messageSource;

    @Override
    public Page<TaskResponseVO> listTasks(Long userId, TaskQueryDTO queryDTO) {
        Pageable pageable = PageRequest.of(queryDTO.getPage() - 1, queryDTO.getLimit(), Sort.by(Sort.Direction.DESC, "createdTime"));
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                // completedDuration 实体里初始化为 0（非 null），否则会被 QBE 当成查询条件
                .withIgnorePaths("completedDuration");
        FocusTask probe = new FocusTask();
        probe.setUserId(userId);
        if (StringUtils.hasText(queryDTO.getStatus())) probe.setStatus(queryDTO.getStatus());
        if (queryDTO.getTagId() != null) probe.setTagId(queryDTO.getTagId().longValue());
        if (queryDTO.getDueDate() != null) probe.setDueDate(queryDTO.getDueDate());
        Page<FocusTask> page = taskRepository.findAll(Example.of(probe, matcher), pageable);

        Page<TaskResponseVO> voPage = page.map(this::toVO);
        return voPage;
    }

    @Override
    public TaskResponseVO createTask(Long userId, TaskCreateDTO createDTO) {
        FocusTask task = new FocusTask();
        BeanUtils.copyProperties(createDTO, task);
        if (createDTO.getTagId() != null) {
            task.setTagId(createDTO.getTagId().longValue());
        }
        task.setUserId(userId);
        task.setCompletedDuration(0);
        task.setStatus("pending");
        task.setCreatedTime(LocalDateTime.now());
        task.setUpdatedTime(LocalDateTime.now());
        FocusTask saved = taskRepository.save(task);
        return toVO(saved);
    }

    @Override
    public TaskResponseVO updateTask(Long userId, Long taskId, TaskUpdateDTO updateDTO) {
        FocusTask task = getUserTask(userId, taskId);
        BeanUtils.copyProperties(updateDTO, task, getNullPropertyNames(updateDTO));
        if (updateDTO.getTagId() != null) {
            task.setTagId(updateDTO.getTagId().longValue());
        }
        task.setUpdatedTime(LocalDateTime.now());
        FocusTask saved = taskRepository.save(task);
        return toVO(saved);
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {
        FocusTask task = getUserTask(userId, taskId);
        taskRepository.delete(task);
    }

    @Override
    public TaskResponseVO archiveTask(Long userId, Long taskId) {
        FocusTask task = getUserTask(userId, taskId);
        task.setStatus("archived");
        task.setUpdatedTime(LocalDateTime.now());
        FocusTask saved = taskRepository.save(task);
        return toVO(saved);
    }

    private FocusTask getUserTask(Long userId, Long taskId) {
        Optional<FocusTask> opt = taskRepository.findById(taskId);
        if (opt.isEmpty() || !opt.get().getUserId().equals(userId)) {
            throw new CustomException(messageSource.getMessage("task.not.exist", null, LocaleContextHolder.getLocale()));
        }
        return opt.get();
    }

    private TaskResponseVO toVO(FocusTask task) {
        TaskResponseVO vo = new TaskResponseVO();
        BeanUtils.copyProperties(task, vo);
        return vo;
    }

    private String[] getNullPropertyNames(Object source) {
        if (source == null) {
            return new String[0];
        }

        List<String> nullPropertyNames = new ArrayList<>();
        Field[] fields = source.getClass().getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(source);
                if (value == null) {
                    nullPropertyNames.add(field.getName());
                }
            } catch (IllegalAccessException e) {
                // ignore
            }
        }

        return nullPropertyNames.toArray(new String[0]);
    }
}
