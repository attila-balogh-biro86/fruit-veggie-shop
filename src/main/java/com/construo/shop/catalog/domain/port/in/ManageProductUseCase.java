package com.construo.shop.catalog.domain.port.in;

import com.construo.shop.catalog.domain.model.Money;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;

/**
 * Inbound port — write-side use cases. Implemented by the application service,
 * driven by inbound adapters (REST, messaging, CLI...).
 */
public interface ManageProductUseCase {

    Product create(CreateProductCommand command);

    Product update(ProductId id, UpdateProductCommand command);

    void delete(ProductId id);

    record CreateProductCommand(String name,
                                String description,
                                ProductCategory category,
                                Money price,
                                int stock) {}

    record UpdateProductCommand(String name,
                                String description,
                                ProductCategory category,
                                Money price,
                                Integer stock) {}
}
