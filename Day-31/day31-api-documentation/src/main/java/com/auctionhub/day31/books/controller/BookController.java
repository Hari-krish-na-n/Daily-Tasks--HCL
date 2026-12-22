package com.auctionhub.day31.books.controller;

import com.auctionhub.day31.books.dto.BookPatchRequest;
import com.auctionhub.day31.books.dto.BookRequest;
import com.auctionhub.day31.books.dto.BookResponse;
import com.auctionhub.day31.books.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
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

@Tag(name = "Books", description = "CRUD, search, and partial update operations for books")
@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "List all books", description = "Returns all books, optionally filtered by category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BookResponse>> getAllBooks(
            @Parameter(description = "Optional category filter (case-insensitive)", example = "Programming")
            @RequestParam(name = "category", required = false) String category) {
        return ResponseEntity.ok(bookService.getAllBooks(category));
    }

    @Operation(summary = "Search books by title", description = "Performs a case-insensitive substring match against book titles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching books returned"),
            @ApiResponse(responseCode = "400", description = "Blank search query",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BookResponse>> searchBooks(
            @Parameter(description = "Title keyword to search", required = true, example = "Java")
            @RequestParam(name = "title") @NotBlank(message = "Search title must not be blank") String title) {
        return ResponseEntity.ok(bookService.searchByTitle(title));
    }

    @Operation(summary = "Get a book by ID", description = "Retrieves a single book resource by its positive numeric identifier.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found",
                    content = @Content(schema = @Schema(implementation = BookResponse.class),
                            examples = @ExampleObject(value = "{\"id\":101,\"authorId\":1,\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"isbn\":\"9780134685991\",\"category\":\"Programming\",\"price\":54.99,\"publishedYear\":2018}"))),
            @ApiResponse(responseCode = "400", description = "Invalid book ID",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = "{\"type\":\"https://api.auctionhub.local/errors/resource-not-found\",\"title\":\"Resource Not Found\",\"status\":404,\"detail\":\"Book not found with id: 999\",\"instance\":\"/api/v1/books/999\"}")))
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponse> getBookById(
            @Parameter(description = "Book ID", required = true, example = "101")
            @PathVariable("id") @Positive(message = "Book ID must be positive") Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @Operation(summary = "Create a new book", description = "Validates and creates a new book with a unique ISBN-10 or ISBN-13.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = "{\"type\":\"https://api.auctionhub.local/errors/validation-error\",\"title\":\"Validation Failed\",\"status\":400,\"detail\":\"One or more request fields failed validation.\",\"instance\":\"/api/v1/books\",\"errors\":{\"isbn\":\"ISBN must be a valid ISBN-10 or ISBN-13 with a valid checksum\"}}"))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = "{\"type\":\"https://api.auctionhub.local/errors/duplicate-isbn\",\"title\":\"Duplicate ISBN\",\"status\":409,\"detail\":\"A book with ISBN '9780134685991' already exists\",\"instance\":\"/api/v1/books\"}")))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponse> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            name = "ValidBook",
                            value = "{\"authorId\":1,\"title\":\"Domain-Driven Design\",\"author\":\"Eric Evans\",\"isbn\":\"9780321125217\",\"category\":\"Architecture\",\"price\":59.99,\"publishedYear\":2003}"
                    )))
            @Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace an existing book", description = "Full replacement update (PUT) of all book fields.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Duplicate ISBN",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponse> replaceBook(
            @Parameter(description = "Book ID", required = true, example = "101")
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.replaceBook(id, request));
    }

    @Operation(summary = "Partially update a book", description = "Updates only the non-null fields supplied in the request body.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book partially updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BookResponse> patchBook(
            @Parameter(description = "Book ID", required = true, example = "101")
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody BookPatchRequest request) {
        return ResponseEntity.ok(bookService.patchBook(id, request));
    }

    @Operation(summary = "Delete a book", description = "Removes a book by ID and returns 204 No Content.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Book not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Book ID", required = true, example = "101")
            @PathVariable("id") @Positive Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
