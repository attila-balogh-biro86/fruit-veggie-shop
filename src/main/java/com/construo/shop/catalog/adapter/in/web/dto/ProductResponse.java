package com.construo.shop.catalog.adapter.in.web.dto;

import com.construo.shop.catalog.domain.model.ProductCategory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        ProductCategory category,
        BigDecimal price,
        String currency,
        int stock,
        Instant createdAt,
        Instant updatedAt
) {}
