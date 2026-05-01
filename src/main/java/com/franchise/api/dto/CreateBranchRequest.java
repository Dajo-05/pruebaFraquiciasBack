package com.franchise.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBranchRequest(@NotBlank(message = "Name must not be blank") String name) {
}
