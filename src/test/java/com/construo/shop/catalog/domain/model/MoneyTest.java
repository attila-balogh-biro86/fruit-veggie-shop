package com.construo.shop.catalog.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {

    @Test
    void roundsToCurrencyDefaultFractionDigits() {
        Money money = Money.of(new BigDecimal("1.239"), "EUR");
        assertEquals(new BigDecimal("1.24"), money.amount());
        assertEquals(Currency.getInstance("EUR"), money.currency());
    }

    @Test
    void roundsHalfUp() {
        Money money = Money.of(new BigDecimal("1.005"), "EUR");
        assertEquals(new BigDecimal("1.01"), money.amount());
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.of(new BigDecimal("-0.01"), "EUR"));
    }

    @Test
    void rejectsNullAmount() {
        assertThrows(NullPointerException.class,
                () -> new Money(null, Currency.getInstance("EUR")));
    }
}
