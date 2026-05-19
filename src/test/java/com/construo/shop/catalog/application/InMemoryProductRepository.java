package com.construo.shop.catalog.application;

import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.port.out.ProductRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory fake of the outbound port. Lets us unit-test ProductService
 * without dragging in JPA — exactly the point of having the port.
 */
class InMemoryProductRepository implements ProductRepository {

    private final Map<ProductId, Product> store = new HashMap<>();

    @Override
    public Product save(Product product) {
        store.put(product.id(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Product> findAll(ProductCategory category) {
        return store.values().stream()
                .filter(p -> category == null || p.category() == category)
                .toList();
    }

    @Override
    public void deleteById(ProductId id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(ProductId id) {
        return store.containsKey(id);
    }

    int size() {
        return store.size();
    }
}
