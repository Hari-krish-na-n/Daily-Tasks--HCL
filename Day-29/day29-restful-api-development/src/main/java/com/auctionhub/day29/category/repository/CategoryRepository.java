package com.auctionhub.day29.category.repository;

import com.auctionhub.day29.category.model.Category;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CategoryRepository {

    private final Map<Long, Category> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public CategoryRepository() {
        save(new Category(null, "Timepieces", "Vintage mechanical watches and chronometers"));
        save(new Category(null, "Collectibles", "Rare memorabilia, coins, and heritage crafts"));
        save(new Category(null, "Fine Art", "Original paintings, sculptures, and prints"));
    }

    public List<Category> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public Category save(Category category) {
        if (category.getId() == null) {
            category.setId(idGenerator.incrementAndGet());
        }
        storage.put(category.getId(), category);
        return category;
    }
}
