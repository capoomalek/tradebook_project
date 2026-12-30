package com.malek.tradebook.portfolio;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;


@RestController
@RequestMapping("/portfolios")
class PortfolioController {

    private final PortfolioRepository repository; 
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
}
