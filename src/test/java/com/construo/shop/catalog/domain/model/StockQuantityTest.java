package com.construo.shop.catalog.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockQuantityTest {

    @Test
    void rejectsNegativeConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new StockQuantity(-1));
    }

    @Test
    void decreaseReturnsNewInstance() {
        StockQuantity stock = new StockQuantity(5);
        StockQuantity after = stock.decrease(2);
        assertEquals(5, stock.value(), "original is immutable");
        assertEquals(3, after.value());
    }

    @Test
    void decreaseBelowZeroIsRejected() {
        StockQuantity stock = new StockQuantity(2);
        assertThrows(IllegalStateException.class, () -> stock.decrease(5));
    }

    @Test
    void increaseReturnsNewInstance() {
        StockQuantity stock = new StockQuantity(0);
        assertEquals(7, stock.increase(7).value());
    }

    @Test
    void negativeDeltasRejected() {
        StockQuantity stock = new StockQuantity(5);
        assertThrows(IllegalArgumentException.class, () -> stock.increase(-1));
        assertThrows(IllegalArgumentException.class, () -> stock.decrease(-1));
    }
}
