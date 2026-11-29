package com.sahaya.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "government_scheme")
public class GovernmentScheme {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, length = 1500)
    private String summary;

    @Column(length = 2000)
    private String eligibility;

    @Column(length = 100)
    private String category;

    @Column(columnDefinition = "text")
    private String benefits;

    @Column(name = "required_documents", columnDefinition = "text")
    private String requiredDocuments;

    @Column(name = "application_url", length = 2048)
    private String applicationUrl;

    @Column(nullable = false)
    private boolean active = true;

    protected GovernmentScheme() {
    }

    public GovernmentScheme(String name, String summary, String eligibility, String category,
                            String benefits, String requiredDocuments, String applicationUrl, boolean active) {
        this.name = name;
        this.summary = summary;
        this.eligibility = eligibility;
        this.category = category;
        this.benefits = benefits;
        this.requiredDocuments = requiredDocuments;
        this.applicationUrl = applicationUrl;
        this.active = active;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getEligibility() { return eligibility; }
    public String getCategory() { return category; }
    public String getBenefits() { return benefits; }
    public String getRequiredDocuments() { return requiredDocuments; }
    public String getApplicationUrl() { return applicationUrl; }
    public boolean isActive() { return active; }

    public void update(String name, String summary, String eligibility, String category,
                       String benefits, String requiredDocuments, String applicationUrl, boolean active) {
        this.name = name;
        this.summary = summary;
        this.eligibility = eligibility;
        this.category = category;
        this.benefits = benefits;
        this.requiredDocuments = requiredDocuments;
        this.applicationUrl = applicationUrl;
        this.active = active;
    }
}
