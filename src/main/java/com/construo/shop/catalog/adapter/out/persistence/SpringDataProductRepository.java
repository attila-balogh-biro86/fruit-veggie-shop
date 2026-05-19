package com.construo.shop.catalog.adapter.out.persistence;

import com.construo.shop.catalog.domain.model.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, UUID> {

    List<ProductJpaEntity> findAllByCategory(ProductCategory category);
}
