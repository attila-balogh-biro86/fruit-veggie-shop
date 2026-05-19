package com.construo.shop.catalog.domain.port.in;

import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;

import java.util.List;
import java.util.Optional;

/**
 * Inbound port — read-side use cases.
 */
public interface QueryProductUseCase {

    Optional<Product> findById(ProductId id);

    List<Product> findAll(ProductCategory category);
}
