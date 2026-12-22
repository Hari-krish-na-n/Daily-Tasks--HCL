package com.auctionhub.day30.books.repository;

import com.auctionhub.day30.books.model.Author;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AuthorRepository {

    private final Map<Long, Author> store = new ConcurrentHashMap<>();

    public AuthorRepository() {
        store.put(1L, new Author(1L, "Joshua Bloch", "USA"));
        store.put(2L, new Author(2L, "Robert C. Martin", "USA"));
        store.put(3L, new Author(3L, "Craig Walls", "USA"));
    }

    public List<Author> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean existsById(Long id) {
        return store.containsKey(id);
    }
}
