package com.construo.shop.catalog.domain.model;

public record StockQuantity(int value) {

    public StockQuantity {
        if (value < 0) {
            throw new IllegalArgumentException("stock quantity must not be negative");
        }
    }

    public StockQuantity decrease(int by) {
        if (by < 0) {
            throw new IllegalArgumentException("decrease amount must not be negative");
        }
        if (by > value) {
            throw new IllegalStateException("insufficient stock");
        }
        return new StockQuantity(value - by);
    }

    public StockQuantity increase(int by) {
        if (by < 0) {
            throw new IllegalArgumentException("increase amount must not be negative");
        }
        return new StockQuantity(value + by);
    }
}
