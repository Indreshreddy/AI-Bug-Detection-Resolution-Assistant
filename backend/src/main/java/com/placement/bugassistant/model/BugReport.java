package com.placement.bugassistant.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class BugReport {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Project project;
 @ManyToOne(optional=false) private AppUser reporter;
 @ManyToOne private AppUser assignee;
 @Column(nullable=false) private String title;
 @Column(nullable=false,length=10000) private String description;
 @Column(length=20000) private String errorLog;
 @Enumerated(EnumType.STRING) private Severity severity=Severity.MEDIUM;
 @Enumerated(EnumType.STRING) private BugStatus status=BugStatus.OPEN;
 private Long duplicateOfId;
 @Column(length=20000) private String aiAnalysis;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 private Instant updatedAt=Instant.now();
 @PreUpdate public void touch(){updatedAt=Instant.now();}
 public Long getId(){return id;} public Project getProject(){return project;} public void setProject(Project v){project=v;}
 public AppUser getReporter(){return reporter;} public void setReporter(AppUser v){reporter=v;}
 public AppUser getAssignee(){return assignee;} public void setAssignee(AppUser v){assignee=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getErrorLog(){return errorLog;} public void setErrorLog(String v){errorLog=v;}
 public Severity getSeverity(){return severity;} public void setSeverity(Severity v){severity=v;}
 public BugStatus getStatus(){return status;} public void setStatus(BugStatus v){status=v;}
 public Long getDuplicateOfId(){return duplicateOfId;} public void setDuplicateOfId(Long v){duplicateOfId=v;}
 public String getAiAnalysis(){return aiAnalysis;} public void setAiAnalysis(String v){aiAnalysis=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
