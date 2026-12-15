package com.exemplo.inventory.dto;

import com.exemplo.inventory.model.InventoryReservation;

public record ReservationResponse(
        String orderNumber,
        String skuCode,
        Integer quantity,
        String status
) {

    public static ReservationResponse from(InventoryReservation reservation) {
        return new ReservationResponse(
                reservation.getOrderNumber(),
                reservation.getSkuCode(),
                reservation.getQuantity(),
                reservation.getStatus().name());
    }

}
