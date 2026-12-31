
package com.placement.bugassistant.repository;

import com.placement.bugassistant.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface BugRepository extends JpaRepository<BugReport, Long> {

    List<BugReport> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    List<BugReport> findByProjectIdAndReporterIdOrderByCreatedAtDesc(
            Long projectId, Long reporterId);

    List<BugReport> findByProjectIdAndAssigneeIdOrderByCreatedAtDesc(
            Long projectId, Long assigneeId);

    List<BugReport> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<BugReport> findByAssigneeIdOrderByCreatedAtDesc(Long assigneeId);

    List<BugReport> findAllByOrderByCreatedAtDesc();

    List<BugReport> findByProjectIdAndTitleContainingIgnoreCase(
            Long projectId, String title);

    Optional<BugReport> findFirstByProjectIdAndTitleIgnoreCase(
            Long projectId, String title);

    boolean existsByProject_IdAndAssignee_Id(Long projectId, Long assigneeId);

    @Query("select b.status, count(b) from BugReport b " +
           "where b.project.id = :pid group by b.status")
    List<Object[]> countByStatus(@Param("pid") Long projectId);

    @Query("select b.severity, count(b) from BugReport b " +
           "where b.project.id = :pid group by b.severity")
    List<Object[]> countBySeverity(@Param("pid") Long projectId);

    @Query("select b.status, count(b) from BugReport b group by b.status")
    List<Object[]> countAllByStatus();
}
