package com.sahaya.service;

import com.sahaya.entity.*;
import com.sahaya.exception.ResourceNotFoundException;
import com.sahaya.repository.*;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EntityLookup {
    private final UserRepository users;
    private final LearningCategoryRepository categories;
    private final LearningResourceRepository resources;
    private final CommunitySurveyRepository surveys;
    private final SurveyQuestionRepository questions;
    private final CommunityProgramRepository programs;
    private final ProgramRegistrationRepository registrations;

    public EntityLookup(UserRepository users, LearningCategoryRepository categories,
                        LearningResourceRepository resources, CommunitySurveyRepository surveys,
                        SurveyQuestionRepository questions, CommunityProgramRepository programs,
                        ProgramRegistrationRepository registrations) {
        this.users = users;
        this.categories = categories;
        this.resources = resources;
        this.surveys = surveys;
        this.questions = questions;
        this.programs = programs;
        this.registrations = registrations;
    }

    public User user(UUID id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public LearningCategory category(UUID id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Learning category", id));
    }

    public LearningResource resource(UUID id) {
        return resources.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Learning resource", id));
    }

    public CommunitySurvey survey(UUID id) {
        return surveys.findById(id).orElseThrow(() -> new ResourceNotFoundException("Survey", id));
    }

    public SurveyQuestion question(UUID id) {
        return questions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Survey question", id));
    }

    public CommunityProgram program(UUID id) {
        return programs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Program", id));
    }

    public ProgramRegistration registration(UUID id) {
        return registrations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program registration", id));
    }
}
