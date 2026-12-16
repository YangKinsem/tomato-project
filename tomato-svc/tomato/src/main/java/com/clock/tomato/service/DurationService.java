package com.clock.tomato.service;

import com.clock.tomato.pojo.dto.DurationCreateDTO;
import com.clock.tomato.pojo.dto.DurationUpdateDTO;
import com.clock.tomato.pojo.vo.DurationResponseVO;

import java.util.List;

/**
 * 时长管理Service接口
 */
public interface DurationService {
    List<DurationResponseVO> listDurations(Long userId, Integer isDefault, Integer isFrequent);
    DurationResponseVO createDuration(Long userId, DurationCreateDTO dto);
    DurationResponseVO updateDuration(Long userId, Long id, DurationUpdateDTO dto);
    void deleteDuration(Long userId, Long id);
}
