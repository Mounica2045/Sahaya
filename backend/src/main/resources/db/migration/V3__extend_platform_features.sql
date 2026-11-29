ALTER TABLE government_scheme ADD COLUMN category VARCHAR(100);
ALTER TABLE government_scheme ADD COLUMN benefits TEXT;
ALTER TABLE government_scheme ADD COLUMN required_documents TEXT;

ALTER TABLE survey_question ADD COLUMN options TEXT;
ALTER TABLE survey_response ADD COLUMN anonymous BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE learning_progress (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    resource_id UUID NOT NULL REFERENCES learning_resource(id) ON DELETE CASCADE,
    completed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_learning_progress_user_resource UNIQUE (user_id, resource_id)
);

CREATE INDEX idx_learning_progress_user ON learning_progress(user_id);

INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000001', 'Women''s Rights', 'womens-rights',
       'Understand rights, protections and trusted sources of support.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'womens-rights');
INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000002', 'Education & Skills', 'education-skills',
       'Explore practical learning and skills development.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'education-skills');
INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000003', 'Health & Hygiene', 'health-hygiene',
       'Find reliable information about health and wellbeing.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'health-hygiene');
INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000004', 'Personal Safety', 'personal-safety',
       'Learn about personal safety and available support.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'personal-safety');
INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000005', 'Financial Literacy', 'financial-literacy',
       'Build confidence with everyday financial decisions.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'financial-literacy');
INSERT INTO learning_category (id, name, slug, description)
SELECT '00000000-0000-4000-8000-000000000006', 'Digital Literacy', 'digital-literacy',
       'Develop practical and safer digital skills.'
WHERE NOT EXISTS (SELECT 1 FROM learning_category WHERE slug = 'digital-literacy');
