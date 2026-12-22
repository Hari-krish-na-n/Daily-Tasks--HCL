package com.auctionhub.day30.books.service;

import com.auctionhub.day30.books.dto.AuthorResponse;
import com.auctionhub.day30.books.dto.BookGroupRequest;
import com.auctionhub.day30.books.dto.BookPatchRequest;
import com.auctionhub.day30.books.dto.BookRequest;
import com.auctionhub.day30.books.dto.BookResponse;
import com.auctionhub.day30.books.model.Author;
import com.auctionhub.day30.books.model.Book;
import com.auctionhub.day30.books.repository.AuthorRepository;
import com.auctionhub.day30.books.repository.BookRepository;
import com.auctionhub.day30.exception.BookNotFoundException;
import com.auctionhub.day30.exception.DuplicateIsbnException;
import com.auctionhub.day30.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<BookResponse> getAllBooks(String category) {
        List<Book> books = (category == null || category.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByCategoryIgnoreCase(category);
        return books.stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toBookResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return toBookResponse(book);
    }

    public List<BookResponse> searchByTitle(String title) {
        return bookRepository.searchByTitleContainingIgnoreCase(title).stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toBookResponse)
                .toList();
    }

    public BookResponse createBook(BookRequest request) {
        Long authorId = request.authorId() != null ? request.authorId() : 1L;
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }
        String normalizedIsbn = BookRepository.normalizeIsbn(request.isbn());
        if (bookRepository.existsByNormalizedIsbn(normalizedIsbn, null)) {
            throw new DuplicateIsbnException(request.isbn().trim());
        }
        Book book = new Book(
                null,
                authorId,
                request.title().trim(),
                request.author().trim(),
                normalizedIsbn,
                request.category().trim(),
                request.price(),
                request.publishedYear(),
                request.publisherEmail() != null ? request.publisherEmail().trim() : null,
                request.promotionEndDate()
        );
        return toBookResponse(bookRepository.save(book));
    }

    public BookResponse replaceBook(Long id, BookRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        Long authorId = request.authorId() != null ? request.authorId() : existing.getAuthorId();
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }
        String normalizedIsbn = BookRepository.normalizeIsbn(request.isbn());
        if (bookRepository.existsByNormalizedIsbn(normalizedIsbn, id)) {
            throw new DuplicateIsbnException(request.isbn().trim());
        }

        existing.setAuthorId(authorId);
        existing.setTitle(request.title().trim());
        existing.setAuthor(request.author().trim());
        existing.setIsbn(normalizedIsbn);
        existing.setCategory(request.category().trim());
        existing.setPrice(request.price());
        existing.setPublishedYear(request.publishedYear());
        existing.setPublisherEmail(request.publisherEmail() != null ? request.publisherEmail().trim() : null);
        existing.setPromotionEndDate(request.promotionEndDate());

        return toBookResponse(bookRepository.save(existing));
    }

    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));

        if (request.authorId() != null) {
            if (!authorRepository.existsById(request.authorId())) {
                throw new ResourceNotFoundException("Author not found with id: " + request.authorId());
            }
            existing.setAuthorId(request.authorId());
        }
        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new IllegalArgumentException("Title must not be blank when provided");
            }
            existing.setTitle(request.title().trim());
        }
        if (request.author() != null) {
            if (request.author().isBlank()) {
                throw new IllegalArgumentException("Author must not be blank when provided");
            }
            existing.setAuthor(request.author().trim());
        }
        if (request.isbn() != null) {
            String normalizedIsbn = BookRepository.normalizeIsbn(request.isbn());
            if (bookRepository.existsByNormalizedIsbn(normalizedIsbn, id)) {
                throw new DuplicateIsbnException(request.isbn().trim());
            }
            existing.setIsbn(normalizedIsbn);
        }
        if (request.category() != null) {
            if (request.category().isBlank()) {
                throw new IllegalArgumentException("Category must not be blank when provided");
            }
            existing.setCategory(request.category().trim());
        }
        if (request.price() != null) {
            existing.setPrice(request.price());
        }
        if (request.publishedYear() != null) {
            existing.setPublishedYear(request.publishedYear());
        }
        if (request.publisherEmail() != null) {
            existing.setPublisherEmail(request.publisherEmail().trim());
        }
        if (request.promotionEndDate() != null) {
            existing.setPromotionEndDate(request.promotionEndDate());
        }

        return toBookResponse(bookRepository.save(existing));
    }

    public BookResponse createWithGroup(BookGroupRequest request) {
        return createBook(new BookRequest(
                request.authorId(),
                request.title(),
                request.author(),
                request.isbn(),
                request.category(),
                request.price(),
                request.publishedYear(),
                null,
                null
        ));
    }

    public BookResponse updateWithGroup(BookGroupRequest request) {
        return replaceBook(request.id(), new BookRequest(
                request.authorId(),
                request.title(),
                request.author(),
                request.isbn(),
                request.category(),
                request.price(),
                request.publishedYear(),
                null,
                null
        ));
    }

    public BookResponse patchWithGroup(Long id, BookGroupRequest request) {
        return patchBook(id, new BookPatchRequest(
                request.authorId(),
                request.title(),
                request.author(),
                request.isbn(),
                request.category(),
                request.price(),
                request.publishedYear(),
                null,
                null
        ));
    }

    public void deleteBook(Long id) {
        if (bookRepository.findById(id).isEmpty()) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }

    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll().stream()
                .sorted(Comparator.comparing(Author::getId))
                .map(a -> new AuthorResponse(a.getId(), a.getName(), a.getCountry()))
                .toList();
    }

    public AuthorResponse getAuthorById(Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
        return new AuthorResponse(author.getId(), author.getName(), author.getCountry());
    }

    public List<BookResponse> getBooksByAuthor(Long authorId) {
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }
        return bookRepository.findByAuthorId(authorId).stream()
                .sorted(Comparator.comparing(Book::getId))
                .map(this::toBookResponse)
                .toList();
    }

    private BookResponse toBookResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getAuthorId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getPrice(),
                book.getPublishedYear(),
                book.getPublisherEmail(),
                book.getPromotionEndDate()
        );
    }
}
