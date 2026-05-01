package com.franchise.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateProductRequest(
        @NotBlank(message = "Name must not be blank") String name,
        @Min(value = 0, message = "Stock must be greater than or equal to 0") int stock
) {
}
