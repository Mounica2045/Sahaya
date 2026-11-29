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
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "learning_resource")
public class LearningResource {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private LearningCategory category;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 1000)
    private String summary;

    @Column(name = "content_url", length = 2048)
    private String contentUrl;

    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;

    @Column(nullable = false)
    private boolean published;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LearningResource() {
    }

    public LearningResource(LearningCategory category, String title, String summary,
                            String contentUrl, String resourceType, boolean published) {
        this.category = category;
        this.title = title;
        this.summary = summary;
        this.contentUrl = contentUrl;
        this.resourceType = resourceType;
        this.published = published;
    }

    public UUID getId() {
        return id;
    }

    public LearningCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getContentUrl() { return contentUrl; }
    public String getResourceType() { return resourceType; }
    public boolean isPublished() { return published; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(LearningCategory category, String title, String summary,
                       String contentUrl, String resourceType, boolean published) {
        this.category = category;
        this.title = title;
        this.summary = summary;
        this.contentUrl = contentUrl;
        this.resourceType = resourceType;
        this.published = published;
    }
}
