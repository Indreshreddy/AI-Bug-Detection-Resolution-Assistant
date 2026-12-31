
package com.placement.bugassistant.controller;

import com.placement.bugassistant.model.*;
import com.placement.bugassistant.repository.*;
import com.placement.bugassistant.service.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/bugs")
public class BugController {

    private final BugRepository bugs;
    private final ProjectRepository projects;
    private final ProjectMemberRepository members;
    private final UserRepository users;
    private final CurrentUser current;
    private final AiService ai;
    private final CommentRepository comments;

    public BugController(
            BugRepository bugs,
            ProjectRepository projects,
            ProjectMemberRepository members,
            UserRepository users,
            CurrentUser current,
            AiService ai,
            CommentRepository comments) {

        this.bugs = bugs;
        this.projects = projects;
        this.members = members;
        this.users = users;
        this.current = current;
        this.ai = ai;
        this.comments = comments;
    }

    record CreateBug(
            @NotNull Long projectId,
            @NotBlank @Size(max = 250) String title,
            @NotBlank @Size(max = 10000) String description,
            @Size(max = 20000) String errorLog,
            Severity severity) {
    }

    record StatusInput(@NotNull BugStatus status) {
    }

    record AssigneeInput(@Email @Size(max = 255) String email) {
    }

    record CommentInput(
            @NotBlank @Size(max = 5000) String body) {
    }

    private void checkBugAccess(BugReport bug) {

        AppUser user = current.get();

        if (user.getRole() == Role.ADMIN) {
            return;
        }

        if (user.getRole() == Role.TESTER
                && bug.getReporter().getId().equals(user.getId())) {
            return;
        }

        if (user.getRole() == Role.DEVELOPER
                && bug.getAssignee() != null
                && bug.getAssignee().getId().equals(user.getId())) {
            return;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "You do not have access to this bug");
    }

    @PostMapping
    @Transactional
    public BugReport create(@Valid @RequestBody CreateBug input) {

        AppUser user = current.get();

        if (user.getRole() != Role.TESTER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only Testers can report bugs");
        }

        Project project = projects.findById(input.projectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        if (project.isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot report a bug in an archived project");
        }

        if (!members.existsByProjectIdAndUserId(
                project.getId(), user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this project");
        }

        String title = input.title().trim();
        String description = input.description().trim();

        if (title.isEmpty() || description.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Title and description cannot be empty");
        }

        BugReport bug = new BugReport();
        bug.setProject(project);
        bug.setReporter(user);
        bug.setTitle(title);
        bug.setDescription(description);
        bug.setErrorLog(input.errorLog() == null
                ? null : input.errorLog().trim());
        bug.setSeverity(input.severity() == null
                ? Severity.MEDIUM : input.severity());

        List<BugReport> duplicates =
                bugs.findByProjectIdAndTitleContainingIgnoreCase(
                        project.getId(), title);

        if (!duplicates.isEmpty()) {
            bug.setDuplicateOfId(duplicates.get(0).getId());
        }

        return bugs.save(bug);
    }

    @GetMapping
    public List<BugReport> list(
            @RequestParam Long projectId) {

        AppUser user = current.get();

        if (user.getRole() == Role.ADMIN) {
            return bugs.findByProjectIdOrderByCreatedAtDesc(projectId);
        }

        if (!members.existsByProjectIdAndUserId(
                projectId, user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not a member of this project");
        }

        if (user.getRole() == Role.TESTER) {
            return bugs.findByProjectIdAndReporterIdOrderByCreatedAtDesc(
                    projectId, user.getId());
        }

        if (user.getRole() == Role.DEVELOPER) {
            return bugs.findByProjectIdAndAssigneeIdOrderByCreatedAtDesc(
                    projectId, user.getId());
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    @GetMapping("/assigned")
    public List<BugReport> assigned() {

        AppUser user = current.get();

        if (user.getRole() != Role.DEVELOPER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Developers can view assigned bugs");
        }

        return bugs.findByAssigneeIdOrderByCreatedAtDesc(user.getId());
    }

    @GetMapping("/all")
    public List<BugReport> all() {

        if (current.get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can view all bugs");
        }

        return bugs.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/{id}")
    public BugReport get(@PathVariable Long id) {

        BugReport bug = bug(id);
        checkBugAccess(bug);

        return bug;
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public BugReport updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusInput input) {

        AppUser user = current.get();

        if (user.getRole() != Role.DEVELOPER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Developers can update bug status");
        }

        BugReport bug = bug(id);

        if (bug.getAssignee() == null
                || !bug.getAssignee().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can update only bugs assigned to you");
        }

        BugStatus newStatus = input.status();

        if (newStatus != BugStatus.IN_PROGRESS
                && newStatus != BugStatus.COMPLETED
                && newStatus != BugStatus.READY_FOR_TESTING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Developers cannot set this bug status");
        }

        if (bug.getStatus() == BugStatus.RESOLVED
                || bug.getStatus() == BugStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resolved or closed bugs cannot be changed by Developers");
        }

        bug.setStatus(newStatus);

        return bugs.save(bug);
    }

    @PatchMapping("/{id}/assignee")
    @Transactional
    public BugReport assign(
            @PathVariable Long id,
            @Valid @RequestBody AssigneeInput input) {

        if (current.get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can assign bugs");
        }

        BugReport bug = bug(id);

        if (bug.getProject().isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot assign bugs in an archived project");
        }

        String email = input.email();

        if (email == null || email.isBlank()) {
            bug.setAssignee(null);
            return bugs.save(bug);
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        AppUser developer = users.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        if (developer.getRole() != Role.DEVELOPER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bug can only be assigned to a Developer");
        }

        if (!members.existsByProjectIdAndUserId(
                bug.getProject().getId(), developer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Developer is not a member of this project");
        }

        bug.setAssignee(developer);

        return bugs.save(bug);
    }

    @PostMapping("/{id}/analyze")
    public Map<String, String> analyze(@PathVariable Long id) {

        BugReport bug = bug(id);
        checkBugAccess(bug);

        if (current.get().getRole() == Role.TESTER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Testers cannot request AI analysis");
        }

        String prompt = """
                Analyze the following software bug.

                Title:
                %s

                Description:
                %s

                Error Log:
                %s

                Provide:
                1. Possible root cause
                2. Technical explanation
                3. Suggested solution
                4. Steps to verify the fix
                """.formatted(
                bug.getTitle(),
                bug.getDescription(),
                bug.getErrorLog() == null
                        ? "No error log provided" : bug.getErrorLog());

        String result = ai.ask(prompt);

        bug.setAiAnalysis(result);
        bugs.save(bug);

        return Map.of("analysis", result);
    }

    @GetMapping("/{id}/comments")
    public List<BugComment> getComments(@PathVariable Long id) {

        BugReport bug = bug(id);
        checkBugAccess(bug);

        return comments.findByBugIdOrderByCreatedAtAsc(id);
    }

    @PostMapping("/{id}/comments")
    @Transactional
    public BugComment addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentInput input) {

        BugReport bug = bug(id);
        checkBugAccess(bug);

        BugComment comment = new BugComment();
        comment.setBug(bug);
        comment.setAuthor(current.get());
        comment.setBody(input.body().trim());

        return comments.save(comment);
    }

    private BugReport bug(Long id) {

        return bugs.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bug not found"));
    }
}
