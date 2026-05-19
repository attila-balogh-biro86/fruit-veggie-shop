package com.construo.shop.catalog.adapter.in.web.mapper;

import com.construo.shop.catalog.adapter.in.web.dto.CreateProductRequest;
import com.construo.shop.catalog.adapter.in.web.dto.ProductResponse;
import com.construo.shop.catalog.adapter.in.web.dto.UpdateProductRequest;
import com.construo.shop.catalog.domain.model.Money;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase.CreateProductCommand;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase.UpdateProductCommand;

public final class ProductWebMapper {

    private ProductWebMapper() {
    }

    public static CreateProductCommand toCommand(CreateProductRequest request) {
        return new CreateProductCommand(
                request.name(),
                request.description(),
                request.category(),
                Money.of(request.price(), request.currency()),
                request.stock()
        );
    }

    public static UpdateProductCommand toCommand(UpdateProductRequest request) {
        Money price = (request.price() != null && request.currency() != null)
                ? Money.of(request.price(), request.currency())
                : null;
        return new UpdateProductCommand(
                request.name(),
                request.description(),
                request.category(),
                price,
                request.stock()
        );
    }

    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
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
}
