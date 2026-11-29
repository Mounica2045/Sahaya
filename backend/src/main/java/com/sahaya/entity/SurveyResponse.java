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
@Table(name = "survey_response")
public class SurveyResponse {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "survey_id", nullable = false)
    private CommunitySurvey survey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private SurveyQuestion question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondent_id")
    private User respondent;

    @Column(nullable = false, columnDefinition = "text")
    private String answer;

    @Column(nullable = false)
    private boolean anonymous;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    protected SurveyResponse() {
    }

    public SurveyResponse(CommunitySurvey survey, SurveyQuestion question, User respondent, String answer,
                          boolean anonymous) {
        this.survey = survey;
        this.question = question;
        this.respondent = respondent;
        this.answer = answer;
        this.anonymous = anonymous;
    }

    public UUID getId() { return id; }
    public CommunitySurvey getSurvey() { return survey; }
    public SurveyQuestion getQuestion() { return question; }
    public User getRespondent() { return respondent; }
    public String getAnswer() { return answer; }
    public Instant getSubmittedAt() { return submittedAt; }
    public boolean isAnonymous() { return anonymous; }

    public void update(CommunitySurvey survey, SurveyQuestion question, User respondent, String answer,
                       boolean anonymous) {
        this.survey = survey;
        this.question = question;
        this.respondent = respondent;
        this.answer = answer;
        this.anonymous = anonymous;
    }
}
