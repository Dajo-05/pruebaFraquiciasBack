package com.franchise.api.mapper;

import com.franchise.api.dto.BranchResponse;
import com.franchise.api.dto.FranchiseResponse;
import com.franchise.api.dto.ProductResponse;
import com.franchise.api.model.BranchEmbedded;
import com.franchise.api.model.FranchiseDocument;
import com.franchise.api.model.ProductEmbedded;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class FranchiseMapper {

    public FranchiseResponse toResponse(FranchiseDocument document) {
        return new FranchiseResponse(
                document.getId(),
                document.getName(),
                Objects.requireNonNullElse(document.getBranches(), List.<BranchEmbedded>of()).stream().map(this::toResponse).toList()
        );
    }

    private BranchResponse toResponse(BranchEmbedded branch) {
        return new BranchResponse(
                branch.getId(),
                branch.getName(),
                Objects.requireNonNullElse(branch.getProducts(), List.<ProductEmbedded>of()).stream().map(this::toResponse).toList()
        );
    }

    private ProductResponse toResponse(ProductEmbedded product) {
        return new ProductResponse(product.getId(), product.getName(), product.getStock());
    }
}
