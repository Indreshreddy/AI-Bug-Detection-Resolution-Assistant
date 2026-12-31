package com.placement.bugassistant.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "bug_verification_reports")
public class BugVerificationReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private BugReport bug;

    @ManyToOne(optional = false)
    private AppUser tester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationResult result;

    @Column(length = 5000)
    private String comments;

    @Column(length = 2000)
    private String evidence;

    @Column(nullable = false)
    private Instant submittedAt = Instant.now();

    public Long getId() {
        return id;
    }

    public BugReport getBug() {
        return bug;
    }

    public void setBug(BugReport bug) {
        this.bug = bug;
    }

    public AppUser getTester() {
        return tester;
    }

    public void setTester(AppUser tester) {
        this.tester = tester;
    }

    public VerificationResult getResult() {
        return result;
    }

    public void setResult(VerificationResult result) {
        this.result = result;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getEvidence() {
        return evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = evidence;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }
}