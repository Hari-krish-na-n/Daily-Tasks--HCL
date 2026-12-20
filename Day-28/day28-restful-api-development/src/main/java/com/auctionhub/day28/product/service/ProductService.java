package com.auctionhub.day28.product.service;

import com.auctionhub.day28.exception.ResourceNotFoundException;
import com.auctionhub.day28.product.dto.ProductPatchRequest;
import com.auctionhub.day28.product.dto.ProductRequest;
import com.auctionhub.day28.product.dto.ProductResponse;
import com.auctionhub.day28.product.model.Product;
import com.auctionhub.day28.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Service layer for the educational in-memory AuctionHub Product API.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> getAllProducts(String category) {
        List<Product> products = (category == null || category.isBlank())
                ? productRepository.findAll()
                : productRepository.findByCategoryIgnoreCase(category);

        return products.stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(
                null,
                request.name().trim(),
                request.description().trim(),
                request.startingPrice(),
                request.category().trim(),
                request.status().trim().toUpperCase()
        );
        return toResponse(productRepository.save(product));
    }

    public ProductResponse replaceProduct(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        existing.setName(request.name().trim());
        existing.setDescription(request.description().trim());
        existing.setStartingPrice(request.startingPrice());
        existing.setCategory(request.category().trim());
        existing.setStatus(request.status().trim().toUpperCase());

        return toResponse(productRepository.save(existing));
    }

    public ProductResponse patchProduct(Long id, ProductPatchRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new IllegalArgumentException("Product name cannot be blank");
            }
            existing.setName(request.name().trim());
        }
        if (request.description() != null) {
            if (request.description().isBlank()) {
                throw new IllegalArgumentException("Description cannot be blank");
            }
            existing.setDescription(request.description().trim());
        }
        if (request.startingPrice() != null) {
            existing.setStartingPrice(request.startingPrice());
        }
        if (request.category() != null) {
            if (request.category().isBlank()) {
                throw new IllegalArgumentException("Category cannot be blank");
            }
            existing.setCategory(request.category().trim());
        }
        if (request.status() != null) {
            if (request.status().isBlank()) {
                throw new IllegalArgumentException("Status cannot be blank");
            }
            existing.setStatus(request.status().trim().toUpperCase());
        }

        return toResponse(productRepository.save(existing));
    }

    public void deleteProduct(Long id) {
        if (!productRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStartingPrice(),
                product.getCategory(),
                product.getStatus()
        );
    }
}
