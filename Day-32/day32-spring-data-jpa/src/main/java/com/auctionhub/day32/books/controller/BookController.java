package com.auctionhub.day32.books.controller;

import com.auctionhub.day32.books.dto.BookPatchRequest;
import com.auctionhub.day32.books.dto.BookRequest;
import com.auctionhub.day32.books.dto.BookResponse;
import com.auctionhub.day32.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;

@Tag(name = "Books", description = "MySQL + Spring Data JPA backed Books API")
@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "List books (optional category filter)")
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(bookService.getAllBooks(category));
    }

    @Operation(summary = "Search books by title or author")
    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> searchBooks(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "author", required = false) String author) {
        return ResponseEntity.ok(bookService.searchBooks(title, author));
    }

    @Operation(summary = "Filter books up to a maximum price (JPQL query)")
    @GetMapping("/max-price")
    public ResponseEntity<List<BookResponse>> getBooksUpToPrice(
            @RequestParam(name = "value") @Positive BigDecimal value) {
        return ResponseEntity.ok(bookService.findBooksUpToPrice(value));
    }

    @Operation(summary = "Count books in a category (native SQL query)")
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> countByCategory(@RequestParam(name = "category") String category) {
        return ResponseEntity.ok(Map.of("category", category, "count", bookService.countByCategory(category)));
    }

    @Operation(summary = "Get book by ID")
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @Operation(summary = "Create book")
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace book")
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> replaceBook(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.replaceBook(id, request));
    }

    @Operation(summary = "Partially update book")
    @PatchMapping("/{id}")
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookPatchRequest request) {
        return ResponseEntity.ok(bookService.patchBook(id, request));
    }

    @Operation(summary = "Delete book")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable @Positive Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
