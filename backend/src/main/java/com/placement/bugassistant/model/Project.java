
package com.placement.bugassistant.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @ManyToOne(optional = false)
    private AppUser owner;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    // Archive support
    @Column(nullable = false)
    private boolean archived = false;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public AppUser getOwner() {
        return owner;
    }

    public void setOwner(AppUser v) {
        owner = v;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
