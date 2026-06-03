package com.example.bai3.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Double price;

    public Long getId() {
        return id;
    }

    public Double getPrice() {
        return price;
    }
}