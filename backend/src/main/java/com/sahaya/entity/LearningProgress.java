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
@Table(name = "learning_progress",
        uniqueConstraints = @UniqueConstraint(name = "uq_learning_progress_user_resource",
                columnNames = {"user_id", "resource_id"}))
public class LearningProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    private LearningResource resource;

    @CreationTimestamp
    @Column(name = "completed_at", nullable = false, updatable = false)
    private Instant completedAt;

    protected LearningProgress() {
    }

    public LearningProgress(User user, LearningResource resource) {
        this.user = user;
        this.resource = resource;
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public LearningResource getResource() { return resource; }
    public Instant getCompletedAt() { return completedAt; }
}
