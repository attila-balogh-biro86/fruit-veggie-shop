package com.construo.shop.catalog.adapter.out.persistence;

import com.construo.shop.catalog.domain.model.Money;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.model.StockQuantity;

import java.util.Currency;

final class ProductPersistenceMapper {

    private ProductPersistenceMapper() {
    }

    static ProductJpaEntity toJpa(Product product) {
        return new ProductJpaEntity(
                product.id().value(),
                product.name(),
                product.description(),
                product.category(),
                product.price().amount(),
                product.price().currency().getCurrencyCode(),
                product.stock().value(),
                product.createdAt(),
                product.updatedAt()
        );
    }

    static Product toDomain(ProductJpaEntity entity) {
        return new Product(
                ProductId.of(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                entity.getCategory(),
                new Money(entity.getPriceAmount(), Currency.getInstance(entity.getPriceCurrency())),
                new StockQuantity(entity.getStockQuantity()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
