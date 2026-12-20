package com.auctionhub.day29.product.service;

import com.auctionhub.day29.category.dto.CategoryResponse;
import com.auctionhub.day29.category.model.Category;
import com.auctionhub.day29.category.repository.CategoryRepository;
import com.auctionhub.day29.exception.ResourceNotFoundException;
import com.auctionhub.day29.product.dto.ProductPatchRequest;
import com.auctionhub.day29.product.dto.ProductRequest;
import com.auctionhub.day29.product.dto.ProductResponse;
import com.auctionhub.day29.product.model.Product;
import com.auctionhub.day29.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<ProductResponse> getAllProducts(String category) {
        List<Product> products = (category == null || category.isBlank())
                ? productRepository.findAll()
                : productRepository.findByCategoryIgnoreCase(category);
        return products.stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(this::toProductResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toProductResponse(product);
    }

    public ProductResponse createProduct(ProductRequest request) {
        Long categoryId = request.categoryId() != null ? request.categoryId() : 1L;
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        Product product = new Product(
                null,
                categoryId,
                request.name().trim(),
                request.description().trim(),
                request.startingPrice(),
                request.category().trim(),
                request.status().trim().toUpperCase()
        );
        return toProductResponse(productRepository.save(product));
    }

    public ProductResponse replaceProduct(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        Long categoryId = request.categoryId() != null ? request.categoryId() : existing.getCategoryId();
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }

        existing.setCategoryId(categoryId);
        existing.setName(request.name().trim());
        existing.setDescription(request.description().trim());
        existing.setStartingPrice(request.startingPrice());
        existing.setCategory(request.category().trim());
        existing.setStatus(request.status().trim().toUpperCase());

        return toProductResponse(productRepository.save(existing));
    }

    public ProductResponse patchProduct(Long id, ProductPatchRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (request.categoryId() != null) {
            if (!categoryRepository.existsById(request.categoryId())) {
                throw new ResourceNotFoundException("Category not found with id: " + request.categoryId());
            }
            existing.setCategoryId(request.categoryId());
        }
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

        return toProductResponse(productRepository.save(existing));
    }

    public void deleteProduct(Long id) {
        if (!productRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getId))
                .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    public List<ProductResponse> getProductsByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return productRepository.findByCategoryId(categoryId).stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(this::toProductResponse)
                .toList();
    }

    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getCategoryId(),
                product.getName(),
                product.getDescription(),
                product.getStartingPrice(),
                product.getCategory(),
                product.getStatus()
        );
    }
}
