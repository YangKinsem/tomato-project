package com.clock.tomato.service.impl;

import com.clock.tomato.pojo.dto.RecordCreateDTO;
import com.clock.tomato.pojo.dto.RecordQueryDTO;
import com.clock.tomato.pojo.po.FocusRecord;
import com.clock.tomato.pojo.po.FocusTag;
import com.clock.tomato.exception.CustomException;
import com.clock.tomato.pojo.vo.RecordResponseVO;
import com.clock.tomato.pojo.vo.RecordStatsVO;
import com.clock.tomato.repository.FocusRecordRepository;
import com.clock.tomato.repository.FocusTagRepository;
import com.clock.tomato.repository.FocusTaskRepository;
import com.clock.tomato.service.RecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 专注记录业务实现
 */
@Service
public class RecordServiceImpl implements RecordService {
    @Autowired
    private FocusRecordRepository focusRecordRepository;

    @Autowired
    private FocusTagRepository focusTagRepository;

    @Autowired
    private FocusTaskRepository focusTaskRepository;

    @Autowired
    private MessageSource messageSource;

    @Override
    public RecordResponseVO createRecord(Long userId, RecordCreateDTO dto) {
        // 标签归属校验：须为系统预设标签或当前用户的自定义标签（且未删除）
        if (dto.getTagId() != null) {
            FocusTag tag = focusTagRepository.findById(dto.getTagId().longValue())
                    .orElseThrow(() -> new CustomException(messageSource.getMessage("tag.not.exist", null, LocaleContextHolder.getLocale())));
            if (Integer.valueOf(1).equals(tag.getDeleted())) {
                throw new CustomException(messageSource.getMessage("tag.not.exist", null, LocaleContextHolder.getLocale()));
            }
            if (tag.getUserId() != null && !tag.getUserId().equals(userId)) {
                throw new CustomException(messageSource.getMessage("tag.no.permission", null, LocaleContextHolder.getLocale()));
            }
        }
        // 事项归属校验
        if (dto.getTaskId() != null) {
            boolean taskBelongs = focusTaskRepository.findById(dto.getTaskId().longValue())
                    .map(t -> t.getUserId().equals(userId))
                    .orElse(false);
            if (!taskBelongs) {
                throw new CustomException(messageSource.getMessage("task.not.exist", null, LocaleContextHolder.getLocale()));
            }
        }

        FocusRecord record = new FocusRecord();
        record.setUserId(userId);
        record.setTagId(dto.getTagId() != null ? dto.getTagId().longValue() : null);
        record.setTaskId(dto.getTaskId() != null ? dto.getTaskId().longValue() : null);
        record.setDuration(dto.getDuration());
        record.setActualDuration(dto.getActualDuration());
        record.setStartTime(dto.getStartTime());
        record.setEndTime(dto.getEndTime());
        record.setStatus(dto.getStatus());
        record.setCreatedTime(LocalDateTime.now());
        focusRecordRepository.save(record);
        RecordResponseVO vo = new RecordResponseVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }

    @Override
    public Page<RecordResponseVO> listRecords(Long userId, RecordQueryDTO query) {
        Pageable pageable = PageRequest.of(query.getPage() - 1, query.getLimit(),
                Sort.by(Sort.Direction.DESC, "startTime"));

        Specification<FocusRecord> spec = (root, cq, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.equal(root.get("userId"), userId));

            if (query.getTagId() != null) {
                predicates.add(cb.equal(root.get("tagId"), query.getTagId().longValue()));
            }
            if (query.getTaskId() != null) {
                predicates.add(cb.equal(root.get("taskId"), query.getTaskId().longValue()));
            }
            if (StringUtils.hasText(query.getStatus())) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }
            if (StringUtils.hasText(query.getStartDate())) {
                // 记录开始时间 >= 查询起始日 00:00
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"),
                    LocalDateTime.parse(query.getStartDate() + "T00:00:00")));
            }
            if (StringUtils.hasText(query.getEndDate())) {
                // 记录开始时间 <= 查询结束日 23:59
                predicates.add(cb.lessThanOrEqualTo(root.get("startTime"),
                    LocalDateTime.parse(query.getEndDate() + "T23:59:59")));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };

        Page<FocusRecord> page = focusRecordRepository.findAll(spec, pageable);
        List<RecordResponseVO> voList = page.getContent().stream().map(record -> {
            RecordResponseVO vo = new RecordResponseVO();
            BeanUtils.copyProperties(record, vo);
            return vo;
        }).collect(Collectors.toList());
        return new PageImpl<>(voList, pageable, page.getTotalElements());
    }

    @Override
    public RecordStatsVO getStats(Long userId, String type, String startDate, String endDate) {
        RecordStatsVO stats = new RecordStatsVO();

        Specification<FocusRecord> spec = (root, cq, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.equal(root.get("userId"), userId));

            if (startDate != null && !startDate.isEmpty()) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"),
                    LocalDateTime.parse(startDate + "T00:00:00")));
            }
            if (endDate != null && !endDate.isEmpty()) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startTime"),
                    LocalDateTime.parse(endDate + "T23:59:59")));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };

        List<FocusRecord> records = focusRecordRepository.findAll(spec);
        stats.setTotalCount(records.size());
        stats.setTotalDuration(records.stream().mapToInt(FocusRecord::getActualDuration).sum());
        stats.setCompletedCount((int) records.stream().filter(r -> "completed".equals(r.getStatus())).count());
        stats.setInterruptedCount((int) records.stream().filter(r -> "interrupted".equals(r.getStatus())).count());

        // 按标签分布统计
        Map<Long, List<FocusRecord>> tagGroupMap = records.stream()
                .filter(r -> r.getTagId() != null)
                .collect(Collectors.groupingBy(FocusRecord::getTagId));

        List<RecordStatsVO.TagDistribution> tagDistributions = new ArrayList<>();
        for (Map.Entry<Long, List<FocusRecord>> entry : tagGroupMap.entrySet()) {
            RecordStatsVO.TagDistribution dist = new RecordStatsVO.TagDistribution();
            dist.setTagId(entry.getKey().intValue());
            List<FocusRecord> tagRecords = entry.getValue();
            dist.setDuration(tagRecords.stream().mapToInt(FocusRecord::getActualDuration).sum());
            dist.setCount(tagRecords.size());
            // 查询标签名称
            focusTagRepository.findById(entry.getKey()).ifPresent(tag -> dist.setTagName(tag.getName()));
            tagDistributions.add(dist);
        }
        stats.setTagDistribution(tagDistributions);

        // 按日期分组统计
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, List<FocusRecord>> dateGroupMap = records.stream()
                .collect(Collectors.groupingBy(r -> r.getStartTime().format(dateFormatter)));

        List<RecordStatsVO.DailyData> dailyDataList = new ArrayList<>();
        for (Map.Entry<String, List<FocusRecord>> entry : dateGroupMap.entrySet()) {
            RecordStatsVO.DailyData daily = new RecordStatsVO.DailyData();
            daily.setDate(entry.getKey());
            List<FocusRecord> dayRecords = entry.getValue();
            daily.setDuration(dayRecords.stream().mapToInt(FocusRecord::getActualDuration).sum());
            daily.setCount(dayRecords.size());
            dailyDataList.add(daily);
        }
        dailyDataList.sort(Comparator.comparing(RecordStatsVO.DailyData::getDate));
        stats.setDailyData(dailyDataList);

        return stats;
    }
}
