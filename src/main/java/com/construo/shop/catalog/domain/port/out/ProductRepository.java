package com.construo.shop.catalog.domain.port.out;

import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port — defined by the domain, implemented by an infrastructure adapter
 * (in this project: JPA). Keeps domain free of persistence concerns.
 */
public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(ProductId id);

    List<Product> findAll(ProductCategory category);

    void deleteById(ProductId id);

    boolean existsById(ProductId id);
}
