package com.auctionhub.day32.books.service;

import com.auctionhub.day32.books.dto.BookPatchRequest;
import com.auctionhub.day32.books.dto.BookRequest;
import com.auctionhub.day32.books.dto.BookResponse;
import com.auctionhub.day32.books.entity.Book;
import com.auctionhub.day32.books.repository.BookRepository;
import com.auctionhub.day32.exception.BookNotFoundException;
import com.auctionhub.day32.exception.DuplicateIsbnException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> getAllBooks(String category) {
        List<Book> books = (category == null || category.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByCategoryIgnoreCase(category.trim());
        return books.stream().map(this::toResponse).toList();
    }

    public BookResponse getBookById(Long id) {
        return toResponse(bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id)));
    }

    public List<BookResponse> searchBooks(String title, String author) {
        if (title != null && !title.isBlank()) {
            return bookRepository.findByTitleContainingIgnoreCase(title.trim()).stream().map(this::toResponse).toList();
        }
        if (author != null && !author.isBlank()) {
            return bookRepository.findByAuthorContainingIgnoreCase(author.trim()).stream().map(this::toResponse).toList();
        }
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<BookResponse> findBooksUpToPrice(BigDecimal maxPrice) {
        return bookRepository.findBooksUpToPrice(maxPrice).stream().map(this::toResponse).toList();
    }

    public long countByCategory(String category) {
        return bookRepository.countBooksByCategoryNative(category);
    }

    @Transactional
    public BookResponse createBook(BookRequest request) {
        String normalizedIsbn = normalizeIsbn(request.isbn());
        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateIsbnException(request.isbn().trim());
        }
        Book saved = bookRepository.save(new Book(
                request.title().trim(),
                request.author().trim(),
                normalizedIsbn,
                request.category().trim(),
                request.price(),
                request.publishedYear()
        ));
        return toResponse(saved);
    }

    @Transactional
    public BookResponse replaceBook(Long id, BookRequest request) {
        Book existing = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        String normalizedIsbn = normalizeIsbn(request.isbn());
        if (bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new DuplicateIsbnException(request.isbn().trim());
        }
        existing.setTitle(request.title().trim());
        existing.setAuthor(request.author().trim());
        existing.setIsbn(normalizedIsbn);
        existing.setCategory(request.category().trim());
        existing.setPrice(request.price());
        existing.setPublishedYear(request.publishedYear());
        return toResponse(bookRepository.save(existing));
    }

    @Transactional
    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book existing = bookRepository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        if (request.title() != null) existing.setTitle(request.title().trim());
        if (request.author() != null) existing.setAuthor(request.author().trim());
        if (request.isbn() != null) {
            String normalizedIsbn = normalizeIsbn(request.isbn());
            if (bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
                throw new DuplicateIsbnException(request.isbn().trim());
            }
            existing.setIsbn(normalizedIsbn);
        }
        if (request.category() != null) existing.setCategory(request.category().trim());
        if (request.price() != null) existing.setPrice(request.price());
        if (request.publishedYear() != null) existing.setPublishedYear(request.publishedYear());
        return toResponse(bookRepository.save(existing));
    }

    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    private String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]", "");
    }

    private BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                b.getCategory(), b.getPrice(), b.getPublishedYear(), b.getCreatedAt(), b.getUpdatedAt());
    }
}
