package com.franchise.api.service;

import com.franchise.api.dto.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseService {

    Mono<FranchiseResponse> createFranchise(CreateFranchiseRequest request);

    Mono<FranchiseResponse> addBranch(String franchiseId, CreateBranchRequest request);

    Mono<FranchiseResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request);

    Mono<Void> deleteProduct(String franchiseId, String branchId, String productId);

    Mono<FranchiseResponse> updateProductStock(String franchiseId, String branchId, String productId, UpdateStockRequest request);

    Flux<TopStockProductResponse> getTopStockProductsByBranch(String franchiseId);

    Mono<FranchiseResponse> updateFranchiseName(String franchiseId, UpdateNameRequest request);

    Mono<FranchiseResponse> updateBranchName(String franchiseId, String branchId, UpdateNameRequest request);

    Mono<FranchiseResponse> updateProductName(String franchiseId, String branchId, String productId, UpdateNameRequest request);
}
