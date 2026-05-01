package com.franchise.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BranchEmbedded {

    private String id;
    private String name;
    private List<ProductEmbedded> products;

    public BranchEmbedded() {
    }

    public BranchEmbedded(String id, String name, List<ProductEmbedded> products) {
        this.id = id;
        this.name = name;
        this.products = products;
    }

    public static BranchEmbedded create(String name) {
        return new BranchEmbedded(UUID.randomUUID().toString(), name, new ArrayList<>());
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

    public List<ProductEmbedded> getProducts() {
        return products;
    }

    public void setProducts(List<ProductEmbedded> products) {
        this.products = products;
    }
}
