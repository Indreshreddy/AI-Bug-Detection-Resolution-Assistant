package com.placement.bugassistant.repository;
import com.placement.bugassistant.model.BugComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CommentRepository extends JpaRepository<BugComment,Long> { List<BugComment> findByBugIdOrderByCreatedAtAsc(Long bugId); }
