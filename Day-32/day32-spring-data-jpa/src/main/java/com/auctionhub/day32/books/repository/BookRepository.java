package com.auctionhub.day32.books.repository;

import com.auctionhub.day32.books.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query methods generated automatically by Spring Data JPA
    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findByCategoryIgnoreCase(String category);

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // Custom JPQL query (targets the Book entity and its Java fields)
    @Query("SELECT b FROM Book b WHERE b.price <= :maxPrice ORDER BY b.price ASC")
    List<Book> findBooksUpToPrice(@Param("maxPrice") BigDecimal maxPrice);

    // Native SQL query example (targets the database table and columns directly)
    @Query(value = "SELECT COUNT(*) FROM books WHERE LOWER(category) = LOWER(:category)", nativeQuery = true)
    long countBooksByCategoryNative(@Param("category") String category);
}
