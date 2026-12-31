
package com.placement.bugassistant.repository;

import com.placement.bugassistant.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findDistinctByOwnerIdOrIdIn(Long ownerId, List<Long> ids);

    boolean existsByOwnerIdAndNameIgnoreCase(Long ownerId, String name);

    List<Project> findByArchivedFalse();

    List<Project> findByArchivedTrue();

}
