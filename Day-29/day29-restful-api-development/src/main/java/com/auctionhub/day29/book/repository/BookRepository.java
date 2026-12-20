package com.auctionhub.day29.book.repository;

import com.auctionhub.day29.book.model.Book;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory Book repository supporting author-scoped queries.
 */
@Repository
public class BookRepository {

    private final Map<Long, Book> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookRepository() {
        save(new Book(null, 1L, "Modern Java Architecture", "Ananya Rao", "978-0-1000-0001-1",
                "Programming", new BigDecimal("650.00"), 2024));
        save(new Book(null, 2L, "Spring Boot Microservices Lab", "Karthik Menon", "978-0-1000-0002-2",
                "Spring Boot", new BigDecimal("720.00"), 2025));
        save(new Book(null, 3L, "Clean Layered Systems", "Meera Nair", "978-0-1000-0003-3",
                "Programming", new BigDecimal("540.00"), 2023));
        save(new Book(null, 1L, "Cloud API Design Handbook", "Ananya Rao", "978-0-1000-0004-4",
                "Architecture", new BigDecimal("590.00"), 2025));
    }

    public List<Book> findAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Book> findByAuthorId(Long authorId) {
        return storage.values().stream()
                .filter(book -> authorId.equals(book.getAuthorId()))
                .toList();
    }

    public List<Book> findByCategoryIgnoreCase(String category) {
        return storage.values().stream()
                .filter(book -> book.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    public List<Book> searchByTitleContainingIgnoreCase(String title) {
        String keyword = title.trim().toLowerCase();
        return storage.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(keyword))
                .toList();
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.incrementAndGet());
        }
        storage.put(book.getId(), book);
        return book;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
