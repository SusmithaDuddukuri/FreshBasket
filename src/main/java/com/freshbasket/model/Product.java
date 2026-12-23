package com.freshbasket.model;

import jakarta.persistence.*;

@Entity
public class Product {
    @Id
    private Long id;
    private String name;
    private String category;
    private int price;
    private String emoji;
    private String place;

    protected Product() {
        // required by JPA
    }

    public Product(Long id, String name, String category, int price, String emoji, String place) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.emoji = emoji;
        this.place = place;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getPlace() {
        return place;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
