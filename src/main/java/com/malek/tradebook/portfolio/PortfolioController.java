package com.malek.tradebook.portfolio;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/portfolios")
class PortfolioController {

    private final PortfolioRepository repository; 
    private static final String DEFAULT_OWNER = "Malek";


    public PortfolioController(PortfolioRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{id}")
    private ResponseEntity<PortfolioResponse> getPortfolio(@PathVariable Long id) {
        return repository.findById(id)
                .map(PortfolioResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    
    @PostMapping
    private ResponseEntity<Void> createPortfolio(@RequestBody PortfolioRequest request,UriComponentsBuilder uriBuilder) {
        Portfolio portfolio = new Portfolio(request.name(), DEFAULT_OWNER);
        
        Portfolio saved = repository.save(portfolio);
        URI location = uriBuilder.path("/portfolios/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).build();
        
    }
    
}
