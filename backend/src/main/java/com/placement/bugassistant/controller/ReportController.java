
package com.placement.bugassistant.controller;

import com.placement.bugassistant.repository.*;
import com.placement.bugassistant.service.CurrentUser;
import com.placement.bugassistant.model.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final BugRepository bugs;
    private final ProjectMemberRepository members;
    private final ProjectRepository projects;
    private final UserRepository users;
    private final CurrentUser current;

    public ReportController(
            BugRepository b,
            ProjectMemberRepository m,
            ProjectRepository p,
            UserRepository u,
            CurrentUser c) {

        bugs = b;
        members = m;
        projects = p;
        users = u;
        current = c;
    }

    // EXISTING PROJECT DASHBOARD REPORT
    @GetMapping("/dashboard")
    Object dashboard(@RequestParam Long projectId) {

        var user = current.get();

        if (user.getRole() != Role.ADMIN &&
            !members.existsByProjectIdAndUserId(
                projectId, user.getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Project membership required"
            );
        }

        var all = bugs.findByProjectIdOrderByCreatedAtDesc(projectId);

        Map<String, Long> status = new LinkedHashMap<>();
        Map<String, Long> severity = new LinkedHashMap<>();

        for (var x : BugStatus.values()) {
            status.put(
                x.name(),
                all.stream()
                    .filter(b -> b.getStatus() == x)
                    .count()
            );
        }

        for (var x : Severity.values()) {
            severity.put(
                x.name(),
                all.stream()
                    .filter(b -> b.getSeverity() == x)
                    .count()
            );
        }

        return Map.of(
            "total", all.size(),
            "byStatus", status,
            "bySeverity", severity,
            "unassigned", all.stream()
                .filter(b -> b.getAssignee() == null)
                .count(),
            "duplicates", all.stream()
                .filter(b -> b.getDuplicateOfId() != null)
                .count()
        );
    }


    // ADMIN OVERVIEW
    @GetMapping("/admin/overview")
    Map<String, Object> adminOverview() {

        var user = current.get();

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only Admin can view overall reports"
            );
        }

        var allProjects = projects.findAll();
        var allUsers = users.findAll();
        var allBugs = bugs.findAll();

        long activeProjects = allProjects.stream()
            .filter(p -> !p.isArchived())
            .count();

        long archivedProjects = allProjects.stream()
            .filter(Project::isArchived)
            .count();

        long admins = allUsers.stream()
            .filter(u -> u.getRole() == Role.ADMIN)
            .count();

        long developers = allUsers.stream()
            .filter(u -> u.getRole() == Role.DEVELOPER)
            .count();

        long testers = allUsers.stream()
            .filter(u -> u.getRole() == Role.TESTER)
            .count();

        // PROJECT-WISE STATISTICS
        List<Map<String, Object>> projectStats = new ArrayList<>();

        for (Project project : allProjects) {

            var projectBugs = allBugs.stream()
                .filter(b -> b.getProject().getId()
                    .equals(project.getId()))
                .toList();

            Map<String, Object> data = new LinkedHashMap<>();

            data.put("projectId", project.getId());
            data.put("projectName", project.getName());
            data.put("archived", project.isArchived());
            data.put("totalBugs", projectBugs.size());

            data.put("openBugs", projectBugs.stream()
                .filter(b -> b.getStatus() == BugStatus.OPEN)
                .count());

            data.put("inProgressBugs", projectBugs.stream()
                .filter(b -> b.getStatus() == BugStatus.IN_PROGRESS)
                .count());

            data.put("completedBugs", projectBugs.stream()
                .filter(b -> b.getStatus() == BugStatus.COMPLETED ||
                             b.getStatus() == BugStatus.READY_FOR_TESTING)
                .count());

            data.put("resolvedBugs", projectBugs.stream()
                .filter(b -> b.getStatus() == BugStatus.RESOLVED)
                .count());

            projectStats.add(data);
        }

        // DEVELOPER-WISE ASSIGNED BUG STATISTICS
        List<Map<String, Object>> developerStats = new ArrayList<>();

        for (AppUser developer : allUsers) {

            if (developer.getRole() != Role.DEVELOPER) {
                continue;
            }

            long assigned = allBugs.stream()
                .filter(b -> b.getAssignee() != null &&
                    b.getAssignee().getId().equals(developer.getId()))
                .count();

            long resolved = allBugs.stream()
                .filter(b -> b.getAssignee() != null &&
                    b.getAssignee().getId().equals(developer.getId()) &&
                    b.getStatus() == BugStatus.RESOLVED)
                .count();

            Map<String, Object> data = new LinkedHashMap<>();

            data.put("developerId", developer.getId());
            data.put("email", developer.getEmail());
            data.put("assignedBugs", assigned);
            data.put("resolvedBugs", resolved);

            developerStats.add(data);
        }

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalProjects", allProjects.size());
        result.put("activeProjects", activeProjects);
        result.put("archivedProjects", archivedProjects);

        result.put("totalUsers", allUsers.size());
        result.put("admins", admins);
        result.put("developers", developers);
        result.put("testers", testers);

        result.put("totalBugs", allBugs.size());

        result.put("projectStatistics", projectStats);
        result.put("developerStatistics", developerStats);

        return result;
    }
}
