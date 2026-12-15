package com.exemplo.inventory.exception;

public class ReservationNotFoundException extends RuntimeException {
    public ReservationNotFoundException(String orderNumber) {
        super("Reserva não encontrada para o pedido %s.".formatted(orderNumber));
    }
}
