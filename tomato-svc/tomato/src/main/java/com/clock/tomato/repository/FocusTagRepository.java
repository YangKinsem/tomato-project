package com.clock.tomato.repository;

import com.clock.tomato.pojo.po.FocusTag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FocusTagRepository extends JpaRepository<FocusTag, Long> {
    List<FocusTag> findByIsDefaultAndDeleted(int isDefault, int deleted);
    List<FocusTag> findByUserIdAndIsDefaultAndDeleted(Long userId, int isDefault, int deleted);
    /** 用户自定义标签(未删除) 或 系统默认标签(未删除) */
    List<FocusTag> findByUserIdAndDeletedOrIsDefaultAndDeleted(Long userId, int d1, int isDefault, int d2);
    /** 全部标签（包含已删除） */
    List<FocusTag> findByUserIdOrIsDefault(Long userId, int isDefault);
    boolean existsByUserIdAndNameAndDeleted(Long userId, String name, int deleted);
    Optional<FocusTag> findById(Long id);
}
