package com.malek.tradebook.portfolio;

import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;
import java.net.URI;


@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class PortfolioControllerTest {
    @Autowired RestTestClient client;
    @Autowired PortfolioRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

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

    @Test 
    void shouldCreatePortfolio() {
        URI location =client.post().uri("/portfolios")
            .body(new PortfolioRequest("New Portfolio"))
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().exists("Location")
            .returnResult(Void.class)
            .getResponseHeaders()
            .getLocation();

        client.get().uri(location)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.name").isEqualTo("New Portfolio")
            .jsonPath("$.owner").isEqualTo("Malek");
        
            
    }

    @Test 
    void shouldReturnOnlyPortfoliosOfOwner() {
        repository.save(new Portfolio("Portfolio 1", "Malek"));
        repository.save(new Portfolio("Portfolio 2", "Malek"));
        repository.save(new Portfolio("Portfolio 3", "Other Owner"));
        
        client.get().uri("/portfolios?page=0&size=3")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.content.length()").isEqualTo(2)
            .jsonPath("$.content[0].owner").isEqualTo("Malek")
            .jsonPath("$.content[1].owner").isEqualTo("Malek");
    }


}
