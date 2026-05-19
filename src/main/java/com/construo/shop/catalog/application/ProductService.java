package com.construo.shop.catalog.application;

import com.construo.shop.catalog.domain.model.Product;
import com.construo.shop.catalog.domain.model.ProductCategory;
import com.construo.shop.catalog.domain.model.ProductId;
import com.construo.shop.catalog.domain.model.StockQuantity;
import com.construo.shop.catalog.domain.port.in.ManageProductUseCase;
import com.construo.shop.catalog.domain.port.in.QueryProductUseCase;
import com.construo.shop.catalog.domain.port.out.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService implements ManageProductUseCase, QueryProductUseCase {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Product create(CreateProductCommand command) {
        Product product = Product.create(
                command.name(),
                command.description(),
                command.category(),
                command.price(),
                new StockQuantity(command.stock())
        );
        return repository.save(product);
    }

    @Override
    public Product update(ProductId id, UpdateProductCommand command) {
        Product product = repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        if (command.name() != null) product.rename(command.name());
        if (command.description() != null) product.changeDescription(command.description());
        if (command.category() != null) product.recategorize(command.category());
        if (command.price() != null) product.reprice(command.price());
        if (command.stock() != null) {
            int delta = command.stock() - product.stock().value();
            if (delta >= 0) product.restock(delta);
            else product.sell(-delta);
        }
        return repository.save(product);
    }

    @Override
    public void delete(ProductId id) {
        if (!repository.existsById(id)) throw new ProductNotFoundException(id);
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(ProductId id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll(ProductCategory category) {
        return repository.findAll(category);
    }
}
