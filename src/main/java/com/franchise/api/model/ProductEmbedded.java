package com.franchise.api.model;

import java.util.UUID;

public class ProductEmbedded {

    private String id;
    private String name;
    private int stock;

    public ProductEmbedded() {
    }

    public ProductEmbedded(String id, String name, int stock) {
        this.id = id;
        this.name = name;
        this.stock = stock;
    }

    public static ProductEmbedded create(String name, int stock) {
        return new ProductEmbedded(UUID.randomUUID().toString(), name, stock);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
