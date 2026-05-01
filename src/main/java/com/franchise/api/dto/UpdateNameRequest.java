package com.franchise.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateNameRequest(@NotBlank(message = "Name must not be blank") String name) {
}
