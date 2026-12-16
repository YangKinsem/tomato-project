package com.clock.tomato.service;

import com.clock.tomato.pojo.dto.*;
import com.clock.tomato.pojo.vo.TagResponseVO;
import java.util.List;

public interface TagService {
    List<TagResponseVO> listTags(Long userId, Integer isDefault, Boolean includeDeleted);
    TagResponseVO createTag(Long userId, TagCreateDTO dto);
    TagResponseVO updateTag(Long userId, Long tagId, TagUpdateDTO dto);
    void deleteTag(Long userId, Long tagId);
} 