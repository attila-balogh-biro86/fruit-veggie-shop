package com.construo.shop.catalog.adapter.in.web.dto;

import com.construo.shop.catalog.domain.model.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @Size(max = 200) String name,
        @Size(max = 2000) String description,
        ProductCategory category,
        @DecimalMin("0.00") BigDecimal price,
        @Size(min = 3, max = 3) String currency,
        @PositiveOrZero Integer stock
) {}
