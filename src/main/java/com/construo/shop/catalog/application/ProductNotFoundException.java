package com.construo.shop.catalog.application;

import com.construo.shop.catalog.domain.model.ProductId;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(ProductId id) {
        super("Product not found: " + id.value());
    }
}
