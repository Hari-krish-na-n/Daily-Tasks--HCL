package com.auctionhub.day28.book.service;

import com.auctionhub.day28.book.dto.BookPatchRequest;
import com.auctionhub.day28.book.dto.BookRequest;
import com.auctionhub.day28.book.dto.BookResponse;
import com.auctionhub.day28.book.model.Book;
import com.auctionhub.day28.book.repository.BookRepository;
import com.auctionhub.day28.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Business logic layer for Books. Handles DTO mapping, search/filter rules,
 * partial update preservation, and not-found validation.
 */
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> getAllBooks(String category) {
        List<Book> books = (category == null || category.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByCategoryIgnoreCase(category);

        return books.stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return toResponse(book);
    }

    public List<BookResponse> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Search query parameter 'title' must not be blank");
        }
        return bookRepository.searchByTitleContainingIgnoreCase(title).stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toResponse)
                .toList();
    }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book(
                null,
                request.title().trim(),
                request.author().trim(),
                request.isbn().trim(),
                request.category().trim(),
                request.price(),
                request.publishedYear()
        );
        return toResponse(bookRepository.save(book));
    }

    public BookResponse replaceBook(Long id, BookRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        existing.setTitle(request.title().trim());
        existing.setAuthor(request.author().trim());
        existing.setIsbn(request.isbn().trim());
        existing.setCategory(request.category().trim());
        existing.setPrice(request.price());
        existing.setPublishedYear(request.publishedYear());

        return toResponse(bookRepository.save(existing));
    }

    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new IllegalArgumentException("Title cannot be blank when provided");
            }
            existing.setTitle(request.title().trim());
        }
        if (request.author() != null) {
            if (request.author().isBlank()) {
                throw new IllegalArgumentException("Author cannot be blank when provided");
            }
            existing.setAuthor(request.author().trim());
        }
        if (request.isbn() != null) {
            if (request.isbn().isBlank()) {
                throw new IllegalArgumentException("ISBN cannot be blank when provided");
            }
            existing.setIsbn(request.isbn().trim());
        }
        if (request.category() != null) {
            if (request.category().isBlank()) {
                throw new IllegalArgumentException("Category cannot be blank when provided");
            }
            existing.setCategory(request.category().trim());
        }
        if (request.price() != null) {
            existing.setPrice(request.price());
        }
        if (request.publishedYear() != null) {
            existing.setPublishedYear(request.publishedYear());
        }

        return toResponse(bookRepository.save(existing));
    }

    public void deleteBook(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getPrice(),
                book.getPublishedYear()
        );
    }
}
