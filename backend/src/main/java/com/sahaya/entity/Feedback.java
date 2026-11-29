package com.sahaya.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "feedback",
        uniqueConstraints = @UniqueConstraint(name = "uq_feedback_program_user",
                columnNames = {"program_id", "user_id"}))
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false)
    private CommunityProgram program;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private short rating;

    @Column(length = 2000)
    private String comments;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    protected Feedback() {
    }

    public Feedback(CommunityProgram program, User user, short rating, String comments) {
        this.program = program;
        this.user = user;
        this.rating = rating;
        this.comments = comments;
    }

    public UUID getId() { return id; }
    public CommunityProgram getProgram() { return program; }
    public User getUser() { return user; }
    public short getRating() { return rating; }
    public String getComments() { return comments; }
    public Instant getSubmittedAt() { return submittedAt; }

    public void update(CommunityProgram program, User user, short rating, String comments) {
        this.program = program;
        this.user = user;
        this.rating = rating;
        this.comments = comments;
    }
}
