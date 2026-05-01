package com.franchise.api.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "franchises")
public class FranchiseDocument {

    @Id
    private String id;
    private String name;
    private List<BranchEmbedded> branches;

    public FranchiseDocument() {
    }

    public FranchiseDocument(String id, String name, List<BranchEmbedded> branches) {
        this.id = id;
        this.name = name;
        this.branches = branches;
    }

    public static FranchiseDocument create(String name) {
        return new FranchiseDocument(null, name, new ArrayList<>());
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

    public List<BranchEmbedded> getBranches() {
        return branches;
    }

    public void setBranches(List<BranchEmbedded> branches) {
        this.branches = branches;
    }
}
