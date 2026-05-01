package com.franchise.api.service;

import com.franchise.api.dto.*;
import com.franchise.api.exception.BranchNotFoundException;
import com.franchise.api.exception.FranchiseNotFoundException;
import com.franchise.api.exception.ProductNotFoundException;
import com.franchise.api.mapper.FranchiseMapper;
import com.franchise.api.model.BranchEmbedded;
import com.franchise.api.model.FranchiseDocument;
import com.franchise.api.model.ProductEmbedded;
import com.franchise.api.repository.FranchiseRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
public class FranchiseServiceImpl implements FranchiseService {

    private final FranchiseRepository franchiseRepository;
    private final FranchiseMapper franchiseMapper;

    public FranchiseServiceImpl(FranchiseRepository franchiseRepository, FranchiseMapper franchiseMapper) {
        this.franchiseRepository = franchiseRepository;
        this.franchiseMapper = franchiseMapper;
    }

    @Override
    public Mono<FranchiseResponse> createFranchise(CreateFranchiseRequest request) {
        return franchiseRepository.save(FranchiseDocument.create(request.name()))
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> addBranch(String franchiseId, CreateBranchRequest request) {
        return findFranchise(franchiseId)
                .map(franchise -> {
                    List<BranchEmbedded> updatedBranches = Stream.concat(
                            safeBranches(franchise).stream(),
                            Stream.of(BranchEmbedded.create(request.name()))
                    ).toList();
                    franchise.setBranches(updatedBranches);
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request) {
        return findFranchise(franchiseId)
                .flatMap(franchise -> findBranch(franchise, branchId)
                        .map(branch -> {
                            List<ProductEmbedded> updatedProducts = Stream.concat(
                                    safeProducts(branch).stream(),
                                    Stream.of(ProductEmbedded.create(request.name(), request.stock()))
                            ).toList();
                            branch.setProducts(updatedProducts);
                            return franchise;
                        }))
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Mono<Void> deleteProduct(String franchiseId, String branchId, String productId) {
        return findFranchise(franchiseId)
                .flatMap(franchise -> findBranch(franchise, branchId)
                        .flatMap(branch -> Flux.fromIterable(safeProducts(branch))
                                .filter(product -> productId.equals(product.getId()))
                                .next()
                                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)))
                                .then(Mono.defer(() -> {
                                    List<ProductEmbedded> updatedProducts = safeProducts(branch).stream()
                                            .filter(product -> !productId.equals(product.getId()))
                                            .toList();
                                    branch.setProducts(updatedProducts);
                                    return franchiseRepository.save(franchise).then();
                                }))));
    }

    @Override
    public Mono<FranchiseResponse> updateProductStock(String franchiseId, String branchId, String productId, UpdateStockRequest request) {
        return findFranchise(franchiseId)
                .flatMap(franchise -> findBranch(franchise, branchId)
                        .flatMap(branch -> findProduct(branch, productId)
                                .map(product -> {
                                    product.setStock(request.stock());
                                    return franchise;
                                })))
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Flux<TopStockProductResponse> getTopStockProductsByBranch(String franchiseId) {
        return findFranchise(franchiseId)
                .flatMapMany(franchise -> Flux.fromIterable(safeBranches(franchise))
                        .flatMap(branch -> Flux.fromIterable(safeProducts(branch))
                                .sort(Comparator.comparingInt(ProductEmbedded::getStock).reversed())
                                .next()
                                .map(product -> new TopStockProductResponse(branch.getName(), product.getName(), product.getStock()))));
    }

    @Override
    public Mono<FranchiseResponse> updateFranchiseName(String franchiseId, UpdateNameRequest request) {
        return findFranchise(franchiseId)
                .map(franchise -> {
                    franchise.setName(request.name());
                    return franchise;
                })
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateBranchName(String franchiseId, String branchId, UpdateNameRequest request) {
        return findFranchise(franchiseId)
                .flatMap(franchise -> findBranch(franchise, branchId)
                        .map(branch -> {
                            branch.setName(request.name());
                            return franchise;
                        }))
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateProductName(String franchiseId, String branchId, String productId, UpdateNameRequest request) {
        return findFranchise(franchiseId)
                .flatMap(franchise -> findBranch(franchise, branchId)
                        .flatMap(branch -> findProduct(branch, productId)
                                .map(product -> {
                                    product.setName(request.name());
                                    return franchise;
                                })))
                .flatMap(franchiseRepository::save)
                .map(franchiseMapper::toResponse);
    }

    private Mono<FranchiseDocument> findFranchise(String franchiseId) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new FranchiseNotFoundException(franchiseId)));
    }

    private Mono<BranchEmbedded> findBranch(FranchiseDocument franchise, String branchId) {
        return Flux.fromIterable(safeBranches(franchise))
                .filter(branch -> branchId.equals(branch.getId()))
                .next()
                .switchIfEmpty(Mono.error(new BranchNotFoundException(branchId)));
    }

    private Mono<ProductEmbedded> findProduct(BranchEmbedded branch, String productId) {
        return Flux.fromIterable(safeProducts(branch))
                .filter(product -> productId.equals(product.getId()))
                .next()
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)));
    }

    private List<BranchEmbedded> safeBranches(FranchiseDocument franchise) {
        return Objects.requireNonNullElse(franchise.getBranches(), List.of());
    }

    private List<ProductEmbedded> safeProducts(BranchEmbedded branch) {
        return Objects.requireNonNullElse(branch.getProducts(), List.of());
    }
}
