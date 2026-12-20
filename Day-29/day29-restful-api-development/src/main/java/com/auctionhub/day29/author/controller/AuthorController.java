package com.auctionhub.day29.author.controller;

import com.auctionhub.day29.author.dto.AuthorResponse;
import com.auctionhub.day29.book.dto.BookResponse;
import com.auctionhub.day29.book.service.BookService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Nested resource controller exposing /api/v1/authors/{authorId}/books
 * and /api/v1/authors/{authorId}/books/{bookId}.
 */
@RestController
@RequestMapping("/api/v1/authors")
public class AuthorController {

    private final BookService bookService;

    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<AuthorResponse>> getAllAuthors() {
        return ResponseEntity.ok(bookService.getAllAuthors());
    }

    @GetMapping(value = "/{authorId}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<AuthorResponse> getAuthorById(@PathVariable("authorId") Long authorId) {
        return ResponseEntity.ok(bookService.getAuthorById(authorId));
    }

    @GetMapping(value = "/{authorId}/books", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(@PathVariable("authorId") Long authorId) {
        return ResponseEntity.ok(bookService.getBooksByAuthor(authorId));
    }

    @GetMapping(value = "/{authorId}/books/{bookId}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> getBookByAuthorAndId(
            @PathVariable("authorId") Long authorId,
            @PathVariable("bookId") Long bookId) {
        return ResponseEntity.ok(bookService.getBookByAuthorAndId(authorId, bookId));
    }
}
