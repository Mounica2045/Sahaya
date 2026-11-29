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
@Table(name = "program_registration",
        uniqueConstraints = @UniqueConstraint(name = "uq_registration_program_user",
                columnNames = {"program_id", "user_id"}))
public class ProgramRegistration {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false)
    private CommunityProgram program;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String status;

    @CreationTimestamp
    @Column(name = "registered_at", nullable = false, updatable = false)
    private Instant registeredAt;

    protected ProgramRegistration() {
    }

    public ProgramRegistration(CommunityProgram program, User user, String status) {
        this.program = program;
        this.user = user;
        this.status = status;
    }

    public UUID getId() { return id; }
    public CommunityProgram getProgram() { return program; }
    public User getUser() { return user; }
    public String getStatus() { return status; }
    public Instant getRegisteredAt() { return registeredAt; }

    public void update(CommunityProgram program, User user, String status) {
        this.program = program;
        this.user = user;
        this.status = status;
    }
}
