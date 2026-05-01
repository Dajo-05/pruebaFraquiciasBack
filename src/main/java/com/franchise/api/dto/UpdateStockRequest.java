package com.franchise.api.dto;

import jakarta.validation.constraints.Min;

public record UpdateStockRequest(@Min(value = 0, message = "Stock must be greater than or equal to 0") int stock) {
}
