package com.clock.tomato.service.impl;

import com.clock.tomato.pojo.dto.*;
import com.clock.tomato.pojo.vo.TagResponseVO;
import com.clock.tomato.pojo.po.FocusTag;
import com.clock.tomato.repository.FocusTagRepository;
import com.clock.tomato.service.TagService;
import com.clock.tomato.exception.CustomException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

@Service
public class TagServiceImpl implements TagService {
    @Autowired
    private FocusTagRepository tagRepository;

    @Autowired
    private MessageSource messageSource;

    @Override
    public List<TagResponseVO> listTags(Long userId, Integer isDefault, Boolean includeDeleted) {
        List<FocusTag> tags;
        boolean showDeleted = Boolean.TRUE.equals(includeDeleted);
        if (showDeleted) {
            // 包含已删除标签：全部标签（用户自定义 + 系统默认）
            tags = tagRepository.findByUserIdOrIsDefault(userId, 1);
        } else if (isDefault != null && isDefault == 1) {
            tags = tagRepository.findByIsDefaultAndDeleted(1, 0);
        } else if (isDefault != null && isDefault == 0) {
            tags = tagRepository.findByUserIdAndIsDefaultAndDeleted(userId, 0, 0);
        } else {
            // 全部标签（未删除的用户自定义 + 未删除的系统默认）
            tags = tagRepository.findByUserIdAndDeletedOrIsDefaultAndDeleted(userId, 0, 1, 0);
        }
        return tags.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TagResponseVO createTag(Long userId, TagCreateDTO dto) {
        // 校验
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new CustomException(messageSource.getMessage("tag.name.empty", null, LocaleContextHolder.getLocale()));
        }
        if (dto.getColor() == null || dto.getColor().trim().isEmpty()) {
            throw new CustomException(messageSource.getMessage("tag.color.empty", null, LocaleContextHolder.getLocale()));
        }
        // 名称唯一性校验（同用户下）
        if (tagRepository.existsByUserIdAndNameAndDeleted(userId, dto.getName(), 0)) {
            throw new CustomException(messageSource.getMessage("tag.name.exists", null, LocaleContextHolder.getLocale()));
        }
        FocusTag tag = new FocusTag();
        tag.setUserId(userId);
        tag.setName(dto.getName());
        tag.setColor(dto.getColor());
        tag.setIsDefault(0);
        tag.setCreatedTime(LocalDateTime.now());
        tag = tagRepository.save(tag);
        return toVO(tag);
    }

    @Override
    @Transactional
    public TagResponseVO updateTag(Long userId, Long tagId, TagUpdateDTO dto) {
        FocusTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("tag.not.exist", null, LocaleContextHolder.getLocale())));
        if (tag.getIsDefault() == 1) {
            throw new CustomException(messageSource.getMessage("tag.default.modify", null, LocaleContextHolder.getLocale()));
        }
        if (!tag.getUserId().equals(userId)) {
            throw new CustomException(messageSource.getMessage("tag.no.permission", null, LocaleContextHolder.getLocale()));
        }
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            // 名称唯一性校验
            if (tagRepository.existsByUserIdAndNameAndDeleted(userId, dto.getName(), 0)
                && !dto.getName().equals(tag.getName())) {
                throw new CustomException(messageSource.getMessage("tag.name.exists", null, LocaleContextHolder.getLocale()));
            }
            tag.setName(dto.getName());
        }
        if (dto.getColor() != null && !dto.getColor().trim().isEmpty()) {
            tag.setColor(dto.getColor());
        }
        tag = tagRepository.save(tag);
        return toVO(tag);
    }

    @Override
    @Transactional
    public void deleteTag(Long userId, Long tagId) {
        FocusTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new CustomException(messageSource.getMessage("tag.not.exist", null, LocaleContextHolder.getLocale())));
        if (tag.getIsDefault() == 1) {
            throw new CustomException(messageSource.getMessage("tag.default.delete", null, LocaleContextHolder.getLocale()));
        }
        if (!tag.getUserId().equals(userId)) {
            throw new CustomException(messageSource.getMessage("tag.no.permission", null, LocaleContextHolder.getLocale()));
        }
        tag.setDeleted(1);
        tagRepository.save(tag);
    }

    private TagResponseVO toVO(FocusTag tag) {
        TagResponseVO vo = new TagResponseVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setColor(tag.getColor());
        vo.setIsDefault(tag.getIsDefault());
        vo.setCreatedTime(tag.getCreatedTime());
        return vo;
    }
} 