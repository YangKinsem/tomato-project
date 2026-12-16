package com.clock.tomato.service;

import com.clock.tomato.pojo.dto.RecordCreateDTO;
import com.clock.tomato.pojo.vo.RecordResponseVO;
import com.clock.tomato.pojo.vo.RecordStatsVO;
import org.springframework.data.domain.Page;

/**
 * 专注记录业务接口
 */
public interface RecordService {
    /**
     * 创建专注记录
     */
    RecordResponseVO createRecord(Long userId, RecordCreateDTO dto);

    /**
     * 分页查询专注记录
     */
    Page<RecordResponseVO> listRecords(Long userId, com.clock.tomato.pojo.dto.RecordQueryDTO query);

    /**
     * 获取专注统计数据
     */
    RecordStatsVO getStats(Long userId, String type, String startDate, String endDate);
}
