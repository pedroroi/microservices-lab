package com.exemplo.inventory.exception;

public class UnknownSkuException extends RuntimeException {
    public UnknownSkuException(String skuCode) {
        super("SKU %s não encontrado.".formatted(skuCode));
    }
}
