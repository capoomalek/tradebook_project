package com.malek.tradebook.portfolio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;


@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class PortfolioControllerTest {
    @Autowired RestTestClient client;
    @Autowired PortfolioRepository repository;

    @Test
    void shouldReturnPortfolioWhenItExists() {
        Portfolio saved = repository.save(new Portfolio("Test Portfolio", "Test Owner"));
        client.get().uri("/portfolios/{id}", saved.getId())
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("Test Portfolio")
            .jsonPath("$.owner").isEqualTo("Test Owner")
            .jsonPath("$.createdAt").isNotEmpty()
            .jsonPath("$.id").isNotEmpty()
            .jsonPath("$.id").isEqualTo(saved.getId());
        

    }

    @Test
    void shouldReturn404WhenPortfolioDoesNotExist() {
        client.get().uri("/portfolios/{id}", 999L)
            .exchange()
            .expectStatus().isNotFound();
    }


}
