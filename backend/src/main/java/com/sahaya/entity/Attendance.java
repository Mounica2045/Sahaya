package com.sahaya.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance")
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false, unique = true)
    private ProgramRegistration registration;

    @Column(nullable = false)
    private boolean attended;

    @CreationTimestamp
    @Column(name = "marked_at", nullable = false, updatable = false)
    private Instant markedAt;

    protected Attendance() {
    }

    public Attendance(ProgramRegistration registration, boolean attended) {
        this.registration = registration;
        this.attended = attended;
    }

    public UUID getId() { return id; }
    public ProgramRegistration getRegistration() { return registration; }
    public boolean isAttended() { return attended; }
    public Instant getMarkedAt() { return markedAt; }

    public void update(ProgramRegistration registration, boolean attended) {
        this.registration = registration;
        this.attended = attended;
    }
}
