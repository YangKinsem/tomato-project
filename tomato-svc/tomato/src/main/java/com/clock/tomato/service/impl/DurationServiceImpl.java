package com.clock.tomato.service.impl;

import com.clock.tomato.exception.CustomException;
import com.clock.tomato.pojo.dto.DurationCreateDTO;
import com.clock.tomato.pojo.dto.DurationUpdateDTO;
import com.clock.tomato.pojo.po.FocusDuration;
import com.clock.tomato.pojo.vo.DurationResponseVO;
import com.clock.tomato.repository.FocusDurationRepository;
import com.clock.tomato.service.DurationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 时长管理Service实现
 */
@Service
public class DurationServiceImpl implements DurationService {
    @Autowired
    private FocusDurationRepository focusDurationRepository;

    @Autowired
    private MessageSource messageSource;

    @Override
    public List<DurationResponseVO> listDurations(Long userId, Integer isDefault, Integer isFrequent) {
        List<FocusDuration> durations;
        if (isFrequent != null) {
            durations = focusDurationRepository.findByUserIdOrIsDefaultAndIsFrequent(userId, 1, isFrequent);
        } else {
            durations = focusDurationRepository.findByUserIdOrIsDefault(userId, 1);
        }
        return durations.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public DurationResponseVO createDuration(Long userId, DurationCreateDTO dto) {
        if (dto.getDuration() == null || dto.getDuration() < 5 || dto.getDuration() > 180) {
            throw new CustomException(messageSource.getMessage("duration.range.invalid", null, LocaleContextHolder.getLocale()));
        }
        if (dto.getIsFrequent() == null || (dto.getIsFrequent() != 0 && dto.getIsFrequent() != 1)) {
            throw new CustomException(messageSource.getMessage("duration.isFrequent.invalid", null, LocaleContextHolder.getLocale()));
        }
        FocusDuration entity = new FocusDuration();
        entity.setUserId(userId);
        entity.setDuration(dto.getDuration());
        entity.setIsDefault(0);
        entity.setIsFrequent(dto.getIsFrequent());
        entity.setCreatedTime(LocalDateTime.now());
        FocusDuration saved = focusDurationRepository.save(entity);
        return toVO(saved);
    }

    @Override
    public DurationResponseVO updateDuration(Long userId, Long id, DurationUpdateDTO dto) {
        if (dto.getIsFrequent() == null || (dto.getIsFrequent() != 0 && dto.getIsFrequent() != 1)) {
            throw new CustomException(messageSource.getMessage("duration.isFrequent.invalid", null, LocaleContextHolder.getLocale()));
        }
        Optional<FocusDuration> optional = focusDurationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new CustomException(messageSource.getMessage("duration.not.exist", null, LocaleContextHolder.getLocale()));
        }
        FocusDuration entity = optional.get();
        if (entity.getIsDefault() == 1) {
            throw new CustomException(messageSource.getMessage("duration.default.modify", null, LocaleContextHolder.getLocale()));
        }
        if (!userId.equals(entity.getUserId())) {
            throw new CustomException(messageSource.getMessage("duration.no.permission", null, LocaleContextHolder.getLocale()));
        }
        entity.setIsFrequent(dto.getIsFrequent());
        FocusDuration saved = focusDurationRepository.save(entity);
        return toVO(saved);
    }

    @Override
    public void deleteDuration(Long userId, Long id) {
        Optional<FocusDuration> optional = focusDurationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new CustomException(messageSource.getMessage("duration.not.exist", null, LocaleContextHolder.getLocale()));
        }
        FocusDuration entity = optional.get();
        if (entity.getIsDefault() == 1) {
            throw new CustomException(messageSource.getMessage("duration.default.delete", null, LocaleContextHolder.getLocale()));
        }
        if (!userId.equals(entity.getUserId())) {
            throw new CustomException(messageSource.getMessage("duration.no.permission", null, LocaleContextHolder.getLocale()));
        }
        focusDurationRepository.deleteById(id);
    }

    private DurationResponseVO toVO(FocusDuration entity) {
        DurationResponseVO vo = new DurationResponseVO();
        vo.setId(entity.getId());
        vo.setDuration(entity.getDuration());
        vo.setIsDefault(entity.getIsDefault());
        vo.setIsFrequent(entity.getIsFrequent());
        vo.setCreatedTime(entity.getCreatedTime());
        return vo;
    }
}
