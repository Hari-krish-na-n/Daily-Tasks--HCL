package com.auctionhub.day29.product.repository;

import com.auctionhub.day29.product.model.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {

    private final Map<Long, Product> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public ProductRepository() {
        save(new Product(null, 1L, "Vintage Brass Chronometer",
                "Restored mechanical ship chronometer with wooden case",
                new BigDecimal("45000.00"), "Timepieces", "APPROVED"));
        save(new Product(null, 2L, "Handwoven Heritage Silk Tapestry",
                "Framed ceremonial textile preserved in museum condition",
                new BigDecimal("28000.00"), "Collectibles", "SUBMITTED"));
        save(new Product(null, 1L, "1955 Manual Winding Dress Watch",
                "Gold-plated mechanical wristwatch with original dial",
                new BigDecimal("62000.00"), "Timepieces", "LIVE"));
    }

    public List<Product> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return storage.values().stream()
                .filter(product -> categoryId.equals(product.getCategoryId()))
                .toList();
    }

    public List<Product> findByCategoryIgnoreCase(String category) {
        return storage.values().stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.incrementAndGet());
        }
        storage.put(product.getId(), product);
        return product;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
