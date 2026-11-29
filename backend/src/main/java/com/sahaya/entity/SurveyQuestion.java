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

import java.util.UUID;

@Entity
@Table(name = "survey_question")
public class SurveyQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "survey_id", nullable = false)
    private CommunitySurvey survey;

    @Column(nullable = false, length = 1000)
    private String prompt;

    @Column(name = "question_type", nullable = false, length = 30)
    private String questionType;

    @Column(name = "question_order", nullable = false)
    private int position;

    @Column(columnDefinition = "text")
    private String options;

    protected SurveyQuestion() {
    }

    public SurveyQuestion(CommunitySurvey survey, String prompt, String questionType, int position,
                          String options) {
        this.survey = survey;
        this.prompt = prompt;
        this.questionType = questionType;
        this.position = position;
        this.options = options;
    }

    public UUID getId() { return id; }
    public CommunitySurvey getSurvey() { return survey; }
    public String getPrompt() { return prompt; }
    public String getQuestionType() { return questionType; }
    public int getPosition() { return position; }
    public java.util.List<String> getOptions() {
        return options == null || options.isBlank() ? java.util.List.of() : java.util.List.of(options.split("\\n"));
    }

    public void update(CommunitySurvey survey, String prompt, String questionType, int position,
                       String options) {
        this.survey = survey;
        this.prompt = prompt;
        this.questionType = questionType;
        this.position = position;
        this.options = options;
    }
}
