package com.construo.shop.catalog.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    private Product anApple(int stock) {
        return Product.create(
                "Apple", "Crisp",
                ProductCategory.FRUIT,
                Money.of(new BigDecimal("0.45"), "EUR"),
                new StockQuantity(stock)
        );
    }

    @Test
    void createAssignsIdAndTimestamps() {
        Product p = anApple(10);
        assertNotNull(p.id());
        assertNotNull(p.createdAt());
        assertEquals(p.createdAt(), p.updatedAt(), "newly created product has equal timestamps");
    }

    @Test
    void sellDecreasesStockAndBumpsUpdatedAt() throws InterruptedException {
        Product p = anApple(10);
        Instant beforeUpdate = p.updatedAt();
        Thread.sleep(2);
        p.sell(3);
        assertEquals(7, p.stock().value());
        assertTrue(p.updatedAt().isAfter(beforeUpdate));
    }

    @Test
    void cannotSellMoreStockThanAvailable() {
        Product p = anApple(2);
        assertThrows(IllegalStateException.class, () -> p.sell(5));
    }

    @Test
    void restockIncreases() {
        Product p = anApple(2);
        p.restock(8);
        assertEquals(10, p.stock().value());
    }

    @Test
    void renameRejectsBlank() {
        Product p = anApple(1);
        assertThrows(IllegalArgumentException.class, () -> p.rename("  "));
    }

    @Test
    void createRejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> Product.create(
                " ", null,
                ProductCategory.VEGETABLE,
                Money.of(new BigDecimal("1.00"), "EUR"),
                new StockQuantity(1)
        ));
    }
}
