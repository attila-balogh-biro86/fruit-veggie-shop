package com.construo.shop.catalog.adapter.in.web;

import com.construo.shop.catalog.application.ProductNotFoundException;
import com.construo.shop.catalog.domain.model.Money;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.model.StockQuantity;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase;
import com.construo.shop.catalog.domain.port.in.QueryProductUseCase;
import com.construo.shop.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, RestExceptionHandler.class})
class ProductControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean ManageProductUseCase manage;
    @MockitoBean QueryProductUseCase query;
    // SecurityConfig wires oauth2ResourceServer.jwt(), which expects a JwtDecoder bean.
    // We never validate a real token in these tests — the jwt() post-processor injects a fake authentication.
    @MockitoBean JwtDecoder jwtDecoder;

    private static Product sampleProduct() {
        return new Product(
                ProductId.of(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                "Apple", "Crisp",
                ProductCategory.FRUIT,
                Money.of(new BigDecimal("0.45"), "EUR"),
                new StockQuantity(10),
                Instant.parse("2026-05-19T00:00:00Z"),
                Instant.parse("2026-05-19T00:00:00Z")
        );
    }

    @Test
    void anonymousRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listReturnsProductsForReadScope() throws Exception {
        given(query.findAll(null)).willReturn(List.of(sampleProduct()));

        mockMvc.perform(get("/api/v1/products")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Apple"))
                .andExpect(jsonPath("$[0].category").value("FRUIT"))
                .andExpect(jsonPath("$[0].currency").value("EUR"));
    }

    @Test
    void getReturns404WhenMissing() throws Exception {
        given(query.findById(any(ProductId.class))).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/products/{id}", UUID.randomUUID())
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.read"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void readScopeCannotWrite() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Pear","category":"FRUIT","price":1.10,"currency":"EUR","stock":5}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void writeScopeCanCreate() throws Exception {
        given(manage.create(any())).willReturn(sampleProduct());

        mockMvc.perform(post("/api/v1/products")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Apple","category":"FRUIT","price":0.45,"currency":"EUR","stock":10}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Apple"));
    }

    @Test
    void createValidatesPayload() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.write")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","category":"FRUIT","price":0.45,"currency":"EUR","stock":10}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteForwardsToUseCase() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        mockMvc.perform(delete("/api/v1/products/{id}", id)
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.write"))))
                .andExpect(status().isNoContent());
        verify(manage).delete(ProductId.of(id));
    }

    @Test
    void deleteReturns404WhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        org.mockito.Mockito.doThrow(new ProductNotFoundException(ProductId.of(id)))
                .when(manage).delete(ProductId.of(id));

        mockMvc.perform(delete("/api/v1/products/{id}", id)
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "catalog.write"))))
                .andExpect(status().isNotFound());
    }
}
