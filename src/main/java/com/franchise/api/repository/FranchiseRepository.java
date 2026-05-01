package com.franchise.api.repository;

import com.franchise.api.model.FranchiseDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface FranchiseRepository extends ReactiveMongoRepository<FranchiseDocument, String> {
}
