package com.exemplo.inventory.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String skuCode, int quantity) {
        super("Não há %d unidades de %s em estoque.".formatted(quantity, skuCode));
    }
}
