package com.clock.tomato.repository;

import com.clock.tomato.pojo.po.FocusRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 专注记录数据访问层
 */
@Repository
public interface FocusRecordRepository extends JpaRepository<FocusRecord, Long>, JpaSpecificationExecutor<FocusRecord> {
    
    /**
     * 根据用户ID查询专注记录列表
     * @param userId 用户ID
     * @return 专注记录列表
     */
    List<FocusRecord> findByUserId(Long userId);
    
    /**
     * 根据用户ID和状态查询专注记录
     * @param userId 用户ID
     * @param status 状态
     * @return 专注记录列表
     */
    List<FocusRecord> findByUserIdAndStatus(Long userId, String status);
    
    /**
     * 根据用户ID和标签ID查询专注记录
     * @param userId 用户ID
     * @param tagId 标签ID
     * @return 专注记录列表
     */
    List<FocusRecord> findByUserIdAndTagId(Long userId, Long tagId);
    
    /**
     * 根据用户ID和时间范围查询专注记录
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 专注记录列表
     */
    List<FocusRecord> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据用户ID和事项ID查询专注记录
     * @param userId 用户ID
     * @param taskId 事项ID
     * @return 专注记录列表
     */
    List<FocusRecord> findByUserIdAndTaskId(Long userId, Long taskId);
    
    /**
     * 统计用户的总专注时长
     * @param userId 用户ID
     * @return 总专注时长（分钟）
     */
    @Query("SELECT SUM(f.actualDuration) FROM FocusRecord f WHERE f.userId = :userId")
    Integer sumActualDurationByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户的总专注次数
     * @param userId 用户ID
     * @return 总专注次数
     */
    @Query("SELECT COUNT(f) FROM FocusRecord f WHERE f.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户按状态分组的专注次数
     * @param userId 用户ID
     * @return 状态和次数的映射
     */
    @Query("SELECT f.status, COUNT(f) FROM FocusRecord f WHERE f.userId = :userId GROUP BY f.status")
    List<Object[]> countByUserIdGroupByStatus(@Param("userId") Integer userId);
    
    /**
     * 根据用户ID查询最近的专注记录
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 专注记录列表
     */
    @Query("SELECT f FROM FocusRecord f WHERE f.userId = :userId ORDER BY f.createdTime DESC")
    List<FocusRecord> findRecentByUserId(@Param("userId") Integer userId, org.springframework.data.domain.Pageable pageable);
} 