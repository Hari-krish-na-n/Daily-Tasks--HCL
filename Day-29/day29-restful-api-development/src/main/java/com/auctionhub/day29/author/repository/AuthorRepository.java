package com.auctionhub.day29.author.repository;

import com.auctionhub.day29.author.model.Author;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory Author repository.
 */
@Repository
public class AuthorRepository {

    private final Map<Long, Author> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public AuthorRepository() {
        save(new Author(null, "Ananya Rao", "India", "Java platform architect and technical author"));
        save(new Author(null, "Karthik Menon", "India", "Distributed systems and Spring Boot instructor"));
        save(new Author(null, "Meera Nair", "India", "Software engineering and clean code specialist"));
    }

    public List<Author> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    public Author save(Author author) {
        if (author.getId() == null) {
            author.setId(idGenerator.incrementAndGet());
        }
        storage.put(author.getId(), author);
        return author;
    }
}
