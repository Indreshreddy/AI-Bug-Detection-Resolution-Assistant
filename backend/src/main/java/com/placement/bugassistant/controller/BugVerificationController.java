
package com.placement.bugassistant.controller;

import com.placement.bugassistant.model.*;
import com.placement.bugassistant.repository.*;
import com.placement.bugassistant.service.CurrentUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/verifications")
public class BugVerificationController {

    private final BugRepository bugs;
    private final BugVerificationRepository reports;
    private final ProjectMemberRepository members;
    private final CurrentUser current;

    public BugVerificationController(
            BugRepository bugs,
            BugVerificationRepository reports,
            ProjectMemberRepository members,
            CurrentUser current) {

        this.bugs = bugs;
        this.reports = reports;
        this.members = members;
        this.current = current;
    }

    record VerificationInput(
            @NotNull VerificationResult result,
            @Size(max = 5000) String comments,
            @Size(max = 2000) String evidence) {
    }

    @PostMapping("/{bugId}")
    @Transactional
    public BugVerificationReport submit(
            @PathVariable Long bugId,
            @Valid @RequestBody VerificationInput input) {

        AppUser user = current.get();

        if (user.getRole() != Role.TESTER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Testers can verify bugs");
        }

        BugReport bug = bugs.findById(bugId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bug not found"));

        if (!members.existsByProjectIdAndUserId(
                bug.getProject().getId(), user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this project");
        }

        if (bug.getStatus() != BugStatus.COMPLETED
                && bug.getStatus() != BugStatus.READY_FOR_TESTING
                && bug.getStatus() != BugStatus.NOT_RESOLVED
                && bug.getStatus() != BugStatus.REOPENED
                && bug.getStatus() != BugStatus.RESOLVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This bug is not ready for verification");
        }

        BugVerificationReport report = new BugVerificationReport();

        report.setBug(bug);
        report.setTester(user);
        report.setResult(input.result());

        report.setComments(input.comments() == null
                ? null : input.comments().trim());

        report.setEvidence(input.evidence() == null
                ? null : input.evidence().trim());

        if (input.result() == VerificationResult.RESOLVED) {
            bug.setStatus(BugStatus.RESOLVED);
        } else {
            bug.setStatus(BugStatus.REOPENED);
        }

        bugs.save(bug);

        return reports.save(report);
    }

    @GetMapping("/my")
    public List<BugVerificationReport> myReports() {

        AppUser user = current.get();

        if (user.getRole() != Role.TESTER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Testers can view their verification reports");
        }

        return reports.findByTesterIdOrderBySubmittedAtDesc(user.getId());
    }

    @GetMapping
    public List<BugVerificationReport> allReports() {

        if (current.get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can view all verification reports");
        }

        return reports.findAllByOrderBySubmittedAtDesc();
    }
}
