package com.malek.tradebook.portfolio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest

public class PortfolioRepositoryTest {

    @Autowired private PortfolioRepository repository;
    @Autowired private TestEntityManager em;
    
    @Test
    void shouldSaveAndFindPortfolio () {
        Portfolio portfolioentity = new Portfolio("PEA", "Malek");
        Portfolio saved = repository.save(portfolioentity);
        em.clear();
        Optional<Portfolio> found = repository.findById(saved.getId());

        

        assertThat(found).hasValueSatisfying(c -> {
            assertThat(c.getName()).isEqualTo("PEA");
            assertThat(c.getOwner()).isEqualTo("Malek");
            assertThat(c.getCreatedAt()).isNotNull();
            assertThat(c.getId()).isEqualTo(saved.getId());
        });

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getName()).isEqualTo("PEA");
        assertThat(saved.getOwner()).isEqualTo("Malek");
    }

    
}
