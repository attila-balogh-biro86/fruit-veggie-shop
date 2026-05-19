package com.construo.shop.catalog.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Product aggregate root. Pure domain — no Spring, no JPA.
 * Invariants are enforced through the constructor and behaviour methods.
 */
public class Product {

    private final ProductId id;
    private String name;
    private String description;
    private ProductCategory category;
    private Money price;
    private StockQuantity stock;
    private final Instant createdAt;
    private Instant updatedAt;

    public Product(ProductId id,
                   String name,
                   String description,
                   ProductCategory category,
                   Money price,
                   StockQuantity stock,
                   Instant createdAt,
                   Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = requireNonBlank(name, "name");
        this.description = description;
        this.category = Objects.requireNonNull(category, "category");
        this.price = Objects.requireNonNull(price, "price");
        this.stock = Objects.requireNonNull(stock, "stock");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static Product create(String name,
                                 String description,
                                 ProductCategory category,
                                 Money price,
                                 StockQuantity stock) {
        Instant now = Instant.now();
        return new Product(ProductId.newId(), name, description, category, price, stock, now, now);
    }

    public void rename(String newName) {
        this.name = requireNonBlank(newName, "name");
        touch();
    }

    public void changeDescription(String newDescription) {
        this.description = newDescription;
        touch();
    }

    public void recategorize(ProductCategory newCategory) {
        this.category = Objects.requireNonNull(newCategory, "category");
        touch();
    }

    public void reprice(Money newPrice) {
        this.price = Objects.requireNonNull(newPrice, "price");
        touch();
    }

    public void restock(int amount) {
        this.stock = stock.increase(amount);
        touch();
    }

    public void sell(int amount) {
        this.stock = stock.decrease(amount);
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    public ProductId id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public ProductCategory category() { return category; }
    public Money price() { return price; }
    public StockQuantity stock() { return stock; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
