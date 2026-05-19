package com.construo.shop.catalog.application;

import com.construo.shop.catalog.domain.model.Money;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase.CreateProductCommand;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase.UpdateProductCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest {

    private InMemoryProductRepository repo;
    private ProductService service;

    @BeforeEach
    void setUp() {
        repo = new InMemoryProductRepository();
        service = new ProductService(repo);
    }

    private Product seedApple() {
        return service.create(new CreateProductCommand(
                "Apple", "Crisp",
                ProductCategory.FRUIT,
                Money.of(new BigDecimal("0.45"), "EUR"),
                10
        ));
    }

    @Test
    void createPersistsProductWithGeneratedId() {
        Product created = seedApple();
        assertNotNull(created.id());
        assertEquals(1, repo.size());
        assertTrue(repo.findById(created.id()).isPresent());
    }

    @Test
    void updateOnlyMutatesProvidedFields() {
        Product created = seedApple();
        Product updated = service.update(created.id(),
                new UpdateProductCommand(null, null, null,
                        Money.of(new BigDecimal("0.50"), "EUR"), null));
        assertEquals(new BigDecimal("0.50"), updated.price().amount());
        assertEquals("Apple", updated.name(), "name untouched");
        assertEquals(10, updated.stock().value(), "stock untouched");
    }

    @Test
    void updateStockDeltaSellsOrRestocks() {
        Product created = seedApple();
        Product reduced = service.update(created.id(),
                new UpdateProductCommand(null, null, null, null, 3));
        assertEquals(3, reduced.stock().value(), "stock=3 should sell 7 units");

        Product restocked = service.update(created.id(),
                new UpdateProductCommand(null, null, null, null, 20));
        assertEquals(20, restocked.stock().value(), "stock=20 should restock 17 units");
    }

    @Test
    void updateMissingProductThrows() {
        ProductId ghost = ProductId.newId();
        UpdateProductCommand cmd = new UpdateProductCommand("X", null, null, null, null);
        assertThrows(ProductNotFoundException.class, () -> service.update(ghost, cmd));
    }

    @Test
    void deleteRemovesProduct() {
        Product created = seedApple();
        service.delete(created.id());
        assertFalse(repo.existsById(created.id()));
    }

    @Test
    void deleteMissingProductThrows() {
        assertThrows(ProductNotFoundException.class, () -> service.delete(ProductId.newId()));
    }

    @Test
    void findAllFiltersByCategory() {
        service.create(new CreateProductCommand("Apple", null, ProductCategory.FRUIT,
                Money.of(new BigDecimal("0.45"), "EUR"), 10));
        service.create(new CreateProductCommand("Carrot", null, ProductCategory.VEGETABLE,
                Money.of(new BigDecimal("0.30"), "EUR"), 5));

        List<Product> all = service.findAll(null);
        List<Product> fruits = service.findAll(ProductCategory.FRUIT);

        assertEquals(2, all.size());
        assertEquals(1, fruits.size());
        assertEquals("Apple", fruits.get(0).name());
    }
}
