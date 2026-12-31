package com.malek.tradebook.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PortfolioRepository extends JpaRepository<Portfolio,Long> {
    Page<PortfolioResponse> findByOwner(String owner, Pageable pageable);
    
}
