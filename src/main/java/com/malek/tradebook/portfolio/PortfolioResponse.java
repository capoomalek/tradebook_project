package com.malek.tradebook.portfolio;
import java.time.Instant;

record PortfolioResponse(Long id, String name , String owner ,Instant createdAt) {
    static PortfolioResponse from (Portfolio portfolio) {
        return new PortfolioResponse(portfolio.getId(), portfolio.getName(), portfolio.getOwner(), portfolio.getCreatedAt());
    }
}
