package com.franchise.api.service;

import com.franchise.api.dto.CreateBranchRequest;
import com.franchise.api.dto.CreateFranchiseRequest;
import com.franchise.api.dto.CreateProductRequest;
import com.franchise.api.dto.UpdateStockRequest;
import com.franchise.api.exception.FranchiseNotFoundException;
import com.franchise.api.mapper.FranchiseMapper;
import com.franchise.api.model.BranchEmbedded;
import com.franchise.api.model.FranchiseDocument;
import com.franchise.api.model.ProductEmbedded;
import com.franchise.api.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceImplTest {

    @Mock
    private FranchiseRepository repository;

    private FranchiseServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FranchiseServiceImpl(repository, new FranchiseMapper());
    }

    @Test
    void createFranchiseShouldSaveAndReturnResponse() {
        FranchiseDocument saved = FranchiseDocument.create("Acme");
        saved.setId("f-1");

        when(repository.save(any(FranchiseDocument.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(service.createFranchise(new CreateFranchiseRequest("Acme")))
                .expectNextMatches(response -> response.id().equals("f-1") && response.name().equals("Acme"))
                .verifyComplete();
    }

    @Test
    void addBranchShouldAppendBranch() {
        FranchiseDocument franchise = new FranchiseDocument("f-1", "Acme", List.of());

        when(repository.findById("f-1")).thenReturn(Mono.just(franchise));
        when(repository.save(any(FranchiseDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(service.addBranch("f-1", new CreateBranchRequest("North")))
                .expectNextMatches(response -> response.branches().size() == 1 && response.branches().get(0).name().equals("North"))
                .verifyComplete();
    }

    @Test
    void addProductShouldAppendProductToBranch() {
        BranchEmbedded branch = new BranchEmbedded("b-1", "North", List.of());
        FranchiseDocument franchise = new FranchiseDocument("f-1", "Acme", List.of(branch));

        when(repository.findById("f-1")).thenReturn(Mono.just(franchise));
        when(repository.save(any(FranchiseDocument.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(service.addProduct("f-1", "b-1", new CreateProductRequest("Rice", 12)))
                .expectNextMatches(response -> response.branches().get(0).products().size() == 1)
                .verifyComplete();
    }

    @Test
    void updateStockShouldFailWhenFranchiseDoesNotExist() {
        when(repository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(service.updateProductStock("missing", "b-1", "p-1", new UpdateStockRequest(10)))
                .expectError(FranchiseNotFoundException.class)
                .verify();
    }

    @Test
    void getTopStockProductsShouldReturnOnePerBranch() {
        BranchEmbedded north = new BranchEmbedded(
                "b-1",
                "North",
                List.of(new ProductEmbedded("p-1", "A", 10), new ProductEmbedded("p-2", "B", 20))
        );
        BranchEmbedded south = new BranchEmbedded(
                "b-2",
                "South",
                List.of(new ProductEmbedded("p-3", "C", 5), new ProductEmbedded("p-4", "D", 7))
        );
        FranchiseDocument franchise = new FranchiseDocument("f-1", "Acme", List.of(north, south));

        when(repository.findById("f-1")).thenReturn(Mono.just(franchise));

        StepVerifier.create(service.getTopStockProductsByBranch("f-1"))
                .expectNextMatches(item -> item.branchName().equals("North") && item.productName().equals("B") && item.stock() == 20)
                .expectNextMatches(item -> item.branchName().equals("South") && item.productName().equals("D") && item.stock() == 7)
                .verifyComplete();
    }
}
