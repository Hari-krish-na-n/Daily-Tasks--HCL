package com.auctionhub.day29.book.service;

import com.auctionhub.day29.author.dto.AuthorResponse;
import com.auctionhub.day29.author.model.Author;
import com.auctionhub.day29.author.repository.AuthorRepository;
import com.auctionhub.day29.book.dto.BookPatchRequest;
import com.auctionhub.day29.book.dto.BookRequest;
import com.auctionhub.day29.book.dto.BookResponse;
import com.auctionhub.day29.book.model.Book;
import com.auctionhub.day29.book.repository.BookRepository;
import com.auctionhub.day29.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Service layer for Books and nested Author -> Books resources.
 */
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
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return toBookResponse(book);
    }

    public List<BookResponse> searchByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Search query parameter 'title' must not be blank");
        }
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
        Book book = new Book(
                null,
                authorId,
                request.title().trim(),
                request.author().trim(),
                request.isbn().trim(),
                request.category().trim(),
                request.price(),
                request.publishedYear()
        );
        return toBookResponse(bookRepository.save(book));
    }

    public BookResponse replaceBook(Long id, BookRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        Long authorId = request.authorId() != null ? request.authorId() : existing.getAuthorId();
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }

        existing.setAuthorId(authorId);
        existing.setTitle(request.title().trim());
        existing.setAuthor(request.author().trim());
        existing.setIsbn(request.isbn().trim());
        existing.setCategory(request.category().trim());
        existing.setPrice(request.price());
        existing.setPublishedYear(request.publishedYear());

        return toBookResponse(bookRepository.save(existing));
    }

    public BookResponse patchBook(Long id, BookPatchRequest request) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (request.authorId() != null) {
            if (!authorRepository.existsById(request.authorId())) {
                throw new ResourceNotFoundException("Author not found with id: " + request.authorId());
            }
            existing.setAuthorId(request.authorId());
        }
        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new IllegalArgumentException("Title cannot be blank");
            }
            existing.setTitle(request.title().trim());
        }
        if (request.author() != null) {
            if (request.author().isBlank()) {
                throw new IllegalArgumentException("Author cannot be blank");
            }
            existing.setAuthor(request.author().trim());
        }
        if (request.isbn() != null) {
            if (request.isbn().isBlank()) {
                throw new IllegalArgumentException("ISBN cannot be blank");
            }
            existing.setIsbn(request.isbn().trim());
        }
        if (request.category() != null) {
            if (request.category().isBlank()) {
                throw new IllegalArgumentException("Category cannot be blank");
            }
            existing.setCategory(request.category().trim());
        }
        if (request.price() != null) {
            existing.setPrice(request.price());
        }
        if (request.publishedYear() != null) {
            existing.setPublishedYear(request.publishedYear());
        }

        return toBookResponse(bookRepository.save(existing));
    }

    public void deleteBook(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
    }

    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll().stream()
                .sorted(Comparator.comparing(Author::getId))
                .map(this::toAuthorResponse)
                .toList();
    }

    public AuthorResponse getAuthorById(Long authorId) {
        Author author = authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
        return toAuthorResponse(author);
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

    public BookResponse getBookByAuthorAndId(Long authorId, Long bookId) {
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
        if (!authorId.equals(book.getAuthorId())) {
            throw new ResourceNotFoundException(
                    "Book " + bookId + " does not belong to author " + authorId);
        }
        return toBookResponse(book);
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
                book.getPublishedYear()
        );
    }

    private AuthorResponse toAuthorResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getCountry(), author.getBio());
    }
}
