package com.construo.shop.catalog.adapter.out.persistence;

import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.port.out.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
class ProductPersistenceAdapter implements ProductRepository {

    private final SpringDataProductRepository jpa;

    ProductPersistenceAdapter(SpringDataProductRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity saved = jpa.save(ProductPersistenceMapper.toJpa(product));
        return ProductPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return jpa.findById(id.value()).map(ProductPersistenceMapper::toDomain);
    }

    @Override
    public List<Product> findAll(ProductCategory category) {
        List<ProductJpaEntity> entities = (category == null)
                ? jpa.findAll()
                : jpa.findAllByCategory(category);
        return entities.stream().map(ProductPersistenceMapper::toDomain).toList();
    }

    @Override
    public void deleteById(ProductId id) {
        jpa.deleteById(id.value());
    }

    @Override
    public boolean existsById(ProductId id) {
        return jpa.existsById(id.value());
    }
}
