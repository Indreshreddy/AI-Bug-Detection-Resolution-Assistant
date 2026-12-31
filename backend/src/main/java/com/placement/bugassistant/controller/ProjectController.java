
package com.placement.bugassistant.controller;

import com.placement.bugassistant.model.*;
import com.placement.bugassistant.repository.*;
import com.placement.bugassistant.service.CurrentUser;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projects;
    private final ProjectMemberRepository members;
    private final UserRepository users;
    private final BugRepository bugs;
    private final CurrentUser current;

    public ProjectController(
            ProjectRepository p,
            ProjectMemberRepository m,
            UserRepository u,
            BugRepository b,
            CurrentUser c) {

        projects = p;
        members = m;
        users = u;
        bugs = b;
        current = c;
    }

    record ProjectInput(
            @NotBlank
            @Size(max = 150)
            String name,
            @Size(max = 5000)
            String description) {}

    record MemberInput(
            @NotBlank
            @Email
            String email) {}

    // LIST ACTIVE PROJECTS
    @GetMapping
    List<Project> list() {

        AppUser user = current.get();

        if (user.getRole() == Role.ADMIN) {
            return projects.findByArchivedFalse();
        }

        List<Long> projectIds = members
                .findByUserId(user.getId())
                .stream()
                .map(member -> member.getProject().getId())
                .toList();

        return projects.findAllById(projectIds)
                .stream()
                .filter(project -> !project.isArchived())
                .toList();
    }

    // ADMIN: VIEW ARCHIVED PROJECTS
    @GetMapping("/archived")
    List<Project> archivedProjects() {

        AppUser user = current.get();

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can view archived projects");
        }

        return projects.findByArchivedTrue();
    }

    // TESTER: CREATE PROJECT
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    Project create(@Valid @RequestBody ProjectInput in) {

        AppUser user = current.get();

        if (user.getRole() != Role.TESTER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only testers can create projects");
        }

        String projectName = in.name().trim();

        if (projectName.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Project name cannot be empty");
        }

        if (projects.existsByOwnerIdAndNameIgnoreCase(
                user.getId(), projectName)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project already exists!");
        }

        Project project = new Project();
        project.setName(projectName);
        project.setDescription(
                in.description() == null
                        ? null
                        : in.description().trim());
        project.setOwner(user);

        projects.save(project);

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        member.setProjectRole(Role.TESTER);

        members.save(member);

        return project;
    }

    // ADMIN: ADD DEVELOPER TO PROJECT
    @PostMapping("/{id}/members")
    @Transactional
    Map<String, Object> add(
            @PathVariable Long id,
            @Valid @RequestBody MemberInput in) {

        AppUser admin = current.get();

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can manage project members");
        }

        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        if (project.isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot add members to an archived project");
        }

        String email = in.email().trim();

        AppUser target = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (target.getRole() != Role.DEVELOPER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only developers can be assigned to projects");
        }

        if (members.existsByProjectIdAndUserId(
                id, target.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Already a project member");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(target);
        member.setProjectRole(Role.DEVELOPER);

        members.save(member);

        return Map.of(
                "message", "Developer added to project",
                "email", target.getEmail(),
                "projectId", project.getId()
        );
    }

    // ADMIN: VIEW PROJECT DETAILS AND MEMBERS
    @GetMapping("/{id}/details")
    Map<String, Object> projectDetails(@PathVariable Long id) {

        AppUser admin = current.get();

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can view project details");
        }

        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        List<Map<String, Object>> projectMembers =
                members.findByProjectId(id)
                        .stream()
                        .map(m -> {
                            Map<String, Object> member =
                                    new HashMap<>();

                            member.put("userId", m.getUser().getId());
                            member.put("email", m.getUser().getEmail());
                            member.put("role",
                                    m.getProjectRole().name());

                            return member;
                        })
                        .toList();

        Map<String, Object> result = new HashMap<>();

        result.put("projectId", project.getId());
        result.put("name", project.getName());
        result.put("description", project.getDescription());
        result.put("archived", project.isArchived());
        result.put("createdAt", project.getCreatedAt());
        result.put("members", projectMembers);

        return result;
    }

    // ADMIN: REMOVE DEVELOPER FROM PROJECT
    @DeleteMapping("/{id}/members/{userId}")
    @Transactional
    Map<String, String> removeDeveloper(
            @PathVariable Long id,
            @PathVariable Long userId) {

        AppUser admin = current.get();

        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can remove project members");
        }

        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        if (project.isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot remove members from an archived project");
        }

        ProjectMember member =
                members.findByProjectIdAndUserId(id, userId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Project member not found"));

        if (member.getProjectRole() != Role.DEVELOPER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only developers can be removed");
        }

        // Prevent removal while the developer has assigned bugs.
        if (bugs.existsByProject_IdAndAssignee_Id(id, userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot remove this developer while bugs are assigned. "
                    + "Reassign or unassign their bugs first.");
        }

        members.delete(member);

        return Map.of(
                "message",
                "Developer removed from project successfully"
        );
    }

    // ADMIN: ARCHIVE PROJECT
    @PatchMapping("/{id}/archive")
    @Transactional
    Map<String, String> archive(@PathVariable Long id) {

        AppUser user = current.get();

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can archive projects");
        }

        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        if (project.isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project is already archived");
        }

        project.setArchived(true);
        projects.save(project);

        return Map.of(
                "message",
                "Project archived successfully");
    }

    // ADMIN: RESTORE PROJECT
    @PatchMapping("/{id}/restore")
    @Transactional
    Map<String, String> restore(@PathVariable Long id) {

        AppUser user = current.get();

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Admin can restore projects");
        }

        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"));

        if (!project.isArchived()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Project is not archived");
        }

        project.setArchived(false);
        projects.save(project);

        return Map.of(
                "message",
                "Project restored successfully");
    }
}
