package com.sahaya.repository;

import com.sahaya.entity.LearningCategory;
import com.sahaya.entity.LearningResource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LearningResourceRepositoryTest {
    @Autowired
    private LearningCategoryRepository categoryRepository;

    @Autowired
    private LearningResourceRepository resourceRepository;

    @Test
    void persistsResourceWithCategoryAndSupportsCrudOperations() {
        LearningCategory category = categoryRepository.save(
                new LearningCategory("Rights in Practice", "rights-in-practice", "Know your rights"));
        LearningResource saved = resourceRepository.save(new LearningResource(
                category, "Know your workplace rights", "An introductory guide",
                "https://example.org/rights", "ARTICLE", true));

        assertThat(resourceRepository.findById(saved.getId())).isPresent();
        assertThat(resourceRepository.findAll()).hasSize(1);

        saved.update(category, "Know your workplace rights",
                "An updated introductory guide", "https://example.org/rights", "ARTICLE", true);
        resourceRepository.save(saved);
        assertThat(resourceRepository.findById(saved.getId()))
                .get()
                .extracting("summary")
                .isEqualTo("An updated introductory guide");

        resourceRepository.deleteById(saved.getId());

        assertThat(resourceRepository.existsById(saved.getId())).isFalse();
        assertThat(categoryRepository.existsBySlug("rights-in-practice")).isTrue();
    }
}
