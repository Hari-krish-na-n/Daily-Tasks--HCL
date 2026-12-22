package com.auctionhub.day30.books.repository;

import com.auctionhub.day30.books.model.Book;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(100);

    public BookRepository() {
        save(new Book(null, 1L, "Effective Java", "Joshua Bloch", "9780134685991",
                "Programming", new BigDecimal("54.99"), 2018, "editorial@pearson.com", LocalDate.now().plusMonths(6)));
        save(new Book(null, 2L, "Clean Code", "Robert C. Martin", "9780132350884",
                "Software Engineering", new BigDecimal("44.50"), 2008, "support@pearson.com", LocalDate.now().plusMonths(6)));
        save(new Book(null, 3L, "Spring in Action", "Craig Walls", "9781617294945",
                "Spring", new BigDecimal("49.99"), 2022, "info@manning.com", LocalDate.now().plusMonths(6)));
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.incrementAndGet());
        }
        store.put(book.getId(), book);
        return book;
    }

    public List<Book> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Book> findByCategoryIgnoreCase(String category) {
        return store.values().stream()
                .filter(b -> b.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    public List<Book> searchByTitleContainingIgnoreCase(String title) {
        String needle = title.trim().toLowerCase();
        return store.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(needle))
                .toList();
    }

    public List<Book> findByAuthorId(Long authorId) {
        return store.values().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .toList();
    }

    public boolean existsByNormalizedIsbn(String normalizedIsbn, Long excludeBookId) {
        return store.values().stream()
                .filter(b -> excludeBookId == null || !excludeBookId.equals(b.getId()))
                .anyMatch(b -> normalizeIsbn(b.getIsbn()).equalsIgnoreCase(normalizedIsbn));
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public static String normalizeIsbn(String isbn) {
        return isbn == null ? "" : isbn.replaceAll("[\\s-]", "");
    }
}
