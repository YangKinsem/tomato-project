package com.clock.tomato.repository;

import com.clock.tomato.pojo.po.FocusTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FocusTaskRepository extends JpaRepository<FocusTask, Long>, JpaSpecificationExecutor<FocusTask> {
    
    /**
     * 根据用户ID查询事项列表
     */
    List<FocusTask> findByUserId(Long userId);
    
    /**
     * 根据用户ID和状态查询事项列表
     */
    List<FocusTask> findByUserIdAndStatus(Long userId, String status);
    
    /**
     * 根据用户ID分页查询事项列表
     */
    Page<FocusTask> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和状态分页查询事项列表
     */
    Page<FocusTask> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
    
    /**
     * 根据用户ID和标签ID查询事项列表
     */
    List<FocusTask> findByUserIdAndTagId(Long userId, Long tagId);
    
    /**
     * 根据用户ID和到期日期查询事项列表
     */
    List<FocusTask> findByUserIdAndDueDate(Long userId, LocalDate dueDate);
    
    /**
     * 根据用户ID和到期日期范围查询事项列表
     */
    List<FocusTask> findByUserIdAndDueDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 根据用户ID查询未完成的事项列表
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.status IN ('pending', 'in_progress')")
    List<FocusTask> findIncompleteTasksByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询已完成的事项列表
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.status = 'completed'")
    List<FocusTask> findCompletedTasksByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询已归档的事项列表
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.status = 'archived'")
    List<FocusTask> findArchivedTasksByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID统计事项总数
     */
    long countByUserId(Long userId);
    
    /**
     * 根据用户ID和状态统计事项数量
     */
    long countByUserIdAndStatus(Long userId, String status);
    
    /**
     * 根据用户ID查询即将到期的事项（3天内）
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.dueDate BETWEEN :today AND :threeDaysLater AND t.status IN ('pending', 'in_progress')")
    List<FocusTask> findUpcomingTasksByUserId(@Param("userId") Long userId, @Param("today") LocalDate today, @Param("threeDaysLater") LocalDate threeDaysLater);
    
    /**
     * 根据用户ID查询逾期的事项
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.dueDate < :today AND t.status IN ('pending', 'in_progress')")
    List<FocusTask> findOverdueTasksByUserId(@Param("userId") Long userId, @Param("today") LocalDate today);
    
    /**
     * 根据用户ID查询需要提醒的事项
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId AND t.reminderTime <= :now AND t.status IN ('pending', 'in_progress')")
    List<FocusTask> findTasksNeedingReminder(@Param("userId") Integer userId, @Param("now") java.time.LocalDateTime now);
    
    /**
     * 根据用户ID和事项ID查询事项（确保用户权限）
     */
    Optional<FocusTask> findByUserIdAndId(Integer userId, Integer id);
    
    /**
     * 根据用户ID查询事项并按创建时间排序
     */
    List<FocusTask> findByUserIdOrderByCreatedTimeDesc(Integer userId);
    
    /**
     * 根据用户ID查询事项并按更新时间排序
     */
    List<FocusTask> findByUserIdOrderByUpdatedTimeDesc(Integer userId);
    
    /**
     * 根据用户ID查询事项并按到期日期排序
     */
    List<FocusTask> findByUserIdOrderByDueDateAsc(Integer userId);
    
    /**
     * 根据用户ID和标签ID分页查询事项
     */
    Page<FocusTask> findByUserIdAndTagId(Integer userId, Integer tagId, Pageable pageable);
    
    /**
     * 根据用户ID和状态查询事项并按创建时间排序
     */
    List<FocusTask> findByUserIdAndStatusOrderByCreatedTimeDesc(Integer userId, String status);
    
    /**
     * 根据用户ID查询事项并按完成时长排序
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId ORDER BY t.completedDuration DESC")
    List<FocusTask> findByUserIdOrderByCompletedDurationDesc(@Param("userId") Integer userId);
    
    /**
     * 根据用户ID查询事项并按目标时长排序
     */
    @Query("SELECT t FROM FocusTask t WHERE t.userId = :userId ORDER BY t.targetDuration DESC")
    List<FocusTask> findByUserIdOrderByTargetDurationDesc(@Param("userId") Integer userId);
} 