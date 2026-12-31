package com.placement.bugassistant.repository;

import com.placement.bugassistant.model.BugVerificationReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BugVerificationRepository
        extends JpaRepository<BugVerificationReport, Long> {

    // Reports for a particular bug
    List<BugVerificationReport>
        findByBugIdOrderBySubmittedAtDesc(Long bugId);

    // Reports submitted by a particular tester
    List<BugVerificationReport>
        findByTesterIdOrderBySubmittedAtDesc(Long testerId);

    // All reports for Admin
    List<BugVerificationReport>
        findAllByOrderBySubmittedAtDesc();
}