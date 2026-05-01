package com.franchise.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateFranchiseRequest(@NotBlank(message = "Name must not be blank") String name) {
}
