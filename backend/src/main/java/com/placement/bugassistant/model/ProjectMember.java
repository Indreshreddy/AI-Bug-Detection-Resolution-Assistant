package com.placement.bugassistant.model;
import jakarta.persistence.*;
@Entity @Table(uniqueConstraints=@UniqueConstraint(columnNames={"project_id","user_id"}))
public class ProjectMember {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Project project;
 @ManyToOne(optional=false) private AppUser user;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role projectRole=Role.DEVELOPER;
 public Long getId(){return id;} public Project getProject(){return project;} public void setProject(Project v){project=v;}
 public AppUser getUser(){return user;} public void setUser(AppUser v){user=v;}
 public Role getProjectRole(){return projectRole;} public void setProjectRole(Role v){projectRole=v;}
}
