CREATE TABLE app_user (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE learning_category (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(120) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE learning_resource (
    id UUID PRIMARY KEY,
    category_id UUID NOT NULL REFERENCES learning_category(id),
    title VARCHAR(180) NOT NULL,
    summary VARCHAR(1000) NOT NULL,
    content_url VARCHAR(2048),
    resource_type VARCHAR(30) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE government_scheme (
    id UUID PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    summary VARCHAR(1500) NOT NULL,
    eligibility VARCHAR(2000),
    application_url VARCHAR(2048),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE community_survey (
    id UUID PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE survey_question (
    id UUID PRIMARY KEY,
    survey_id UUID NOT NULL REFERENCES community_survey(id) ON DELETE CASCADE,
    prompt VARCHAR(1000) NOT NULL,
    question_type VARCHAR(30) NOT NULL,
    question_order INTEGER NOT NULL,
    CONSTRAINT uq_survey_question_position UNIQUE (survey_id, question_order)
);

CREATE TABLE survey_response (
    id UUID PRIMARY KEY,
    survey_id UUID NOT NULL REFERENCES community_survey(id),
    question_id UUID NOT NULL REFERENCES survey_question(id),
    respondent_id UUID REFERENCES app_user(id) ON DELETE SET NULL,
    answer TEXT NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE community_program (
    id UUID PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    location VARCHAR(300) NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_program_dates CHECK (ends_at >= starts_at)
);

CREATE TABLE program_registration (
    id UUID PRIMARY KEY,
    program_id UUID NOT NULL REFERENCES community_program(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL,
    registered_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_registration_program_user UNIQUE (program_id, user_id)
);

CREATE TABLE attendance (
    id UUID PRIMARY KEY,
    registration_id UUID NOT NULL UNIQUE REFERENCES program_registration(id) ON DELETE CASCADE,
    attended BOOLEAN NOT NULL,
    marked_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE feedback (
    id UUID PRIMARY KEY,
    program_id UUID NOT NULL REFERENCES community_program(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    rating SMALLINT NOT NULL,
    comments VARCHAR(2000),
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_feedback_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT uq_feedback_program_user UNIQUE (program_id, user_id)
);

CREATE TABLE saved_resource (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    resource_id UUID NOT NULL REFERENCES learning_resource(id) ON DELETE CASCADE,
    saved_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_saved_resource_user_resource UNIQUE (user_id, resource_id)
);

CREATE INDEX idx_resource_category_published ON learning_resource(category_id, published);
CREATE INDEX idx_survey_response_survey ON survey_response(survey_id);
CREATE INDEX idx_survey_response_question ON survey_response(question_id);
CREATE INDEX idx_program_starts_at ON community_program(starts_at);
CREATE INDEX idx_registration_user ON program_registration(user_id);
CREATE INDEX idx_saved_resource_user ON saved_resource(user_id);
