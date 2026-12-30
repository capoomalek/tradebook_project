package com.malek.tradebook.portfolio;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;


@Entity
@Table(name = "Portfolios")
public class Portfolio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "owner", nullable = false)
    private String owner;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Portfolio(String name, String owner) {
        this.name = name;
        this.owner = owner;
    }
    protected Portfolio() {
        // Default constructor for JPA
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }



    public String getName() {
        return name;
    }
    public String getOwner() {
        return owner;
    }
    public Long getId() {
        return id;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}