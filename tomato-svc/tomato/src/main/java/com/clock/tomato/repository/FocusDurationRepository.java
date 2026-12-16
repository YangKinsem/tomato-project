package com.clock.tomato.repository;

import com.clock.tomato.pojo.po.FocusDuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 时长预设Repository
 */
@Repository
public interface FocusDurationRepository extends JpaRepository<FocusDuration, Long> {
    List<FocusDuration> findByUserIdOrIsDefault(Long userId, Integer isDefault);
    List<FocusDuration> findByUserIdOrIsDefaultAndIsFrequent(Long userId, Integer isDefault, Integer isFrequent);
} 