package com.construo.shop.catalog.adapter.in.web;

import com.construo.shop.catalog.adapter.in.web.dto.CreateProductRequest;
import com.construo.shop.catalog.adapter.in.web.dto.ProductResponse;
import com.construo.shop.catalog.adapter.in.web.dto.UpdateProductRequest;
import com.construo.shop.catalog.adapter.in.web.mapper.ProductWebMapper;
import com.construo.shop.catalog.application.ProductNotFoundException;
import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase;
import com.construo.shop.catalog.domain.port.in.QueryProductUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {

    private final ManageProductUseCase manage;
    private final QueryProductUseCase query;

    ProductController(ManageProductUseCase manage, QueryProductUseCase query) {
        this.manage = manage;
        this.query = query;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_catalog.read')")
    public List<ProductResponse> list(@RequestParam(required = false) ProductCategory category) {
        return query.findAll(category).stream().map(ProductWebMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_catalog.read')")
    public ProductResponse get(@PathVariable UUID id) {
        Product product = query.findById(ProductId.of(id))
                .orElseThrow(() -> new ProductNotFoundException(ProductId.of(id)));
        return ProductWebMapper.toResponse(product);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_catalog.write')")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        Product created = manage.create(ProductWebMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id().value()).toUri();
        return ResponseEntity.created(location).body(ProductWebMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_catalog.write')")
    public ProductResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateProductRequest request) {
        Product updated = manage.update(ProductId.of(id), ProductWebMapper.toCommand(request));
        return ProductWebMapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_catalog.write')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        manage.delete(ProductId.of(id));
        return ResponseEntity.noContent().build();
    }
}
