package com.auctionhub.day30.books.controller;

import com.auctionhub.day30.books.dto.BookGroupRequest;
import com.auctionhub.day30.books.dto.BookPatchRequest;
import com.auctionhub.day30.books.dto.BookRequest;
import com.auctionhub.day30.books.dto.BookResponse;
import com.auctionhub.day30.books.service.BookService;
import com.auctionhub.day30.books.validation.ValidationGroups.CreateGroup;
import com.auctionhub.day30.books.validation.ValidationGroups.PatchGroup;
import com.auctionhub.day30.books.validation.ValidationGroups.UpdateGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.MediaType;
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

import java.net.URI;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(bookService.getAllBooks(category));
    }

    @GetMapping(value = "/search", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<BookResponse>> searchBooks(
            @RequestParam(name = "title") @NotBlank(message = "Search title must not be blank") String title) {
        return ResponseEntity.ok(bookService.searchByTitle(title));
    }

    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<BookResponse> getBookById(
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @PostMapping(
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> replaceBook(
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.replaceBook(id, request));
    }

    @PatchMapping(
            value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE}
    )
    public ResponseEntity<BookResponse> patchBook(
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id,
            @Valid @RequestBody BookPatchRequest request) {
        return ResponseEntity.ok(bookService.patchBook(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    // --- Validation Groups Demonstration Endpoints ---

    @PostMapping("/groups")
    public ResponseEntity<BookResponse> createBookWithGroup(
            @Validated(CreateGroup.class) @RequestBody BookGroupRequest request) {
        BookResponse created = bookService.createWithGroup(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/books/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/groups")
    public ResponseEntity<BookResponse> updateBookWithGroup(
            @Validated(UpdateGroup.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(bookService.updateWithGroup(request));
    }

    @PatchMapping("/groups/{id}")
    public ResponseEntity<BookResponse> patchBookWithGroup(
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id,
            @Validated(PatchGroup.class) @RequestBody BookGroupRequest request) {
        return ResponseEntity.ok(bookService.patchWithGroup(id, request));
    }
}
