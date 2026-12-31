package com.placement.bugassistant.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class BugComment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private BugReport bug;
 @ManyToOne(optional=false) private AppUser author;
 @Column(nullable=false,length=5000) private String body;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public BugReport getBug(){return bug;} public void setBug(BugReport v){bug=v;}
 public AppUser getAuthor(){return author;} public void setAuthor(AppUser v){author=v;}
 public String getBody(){return body;} public void setBody(String v){body=v;}
 public Instant getCreatedAt(){return createdAt;}
}
