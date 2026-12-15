package com.exemplo.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
        @NotBlank String orderNumber,
        @NotBlank String skuCode,
        @NotNull @Positive Integer quantity
) {
}