package com.auctionhub.day32.auctionhub;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "AuctionHub Products", description = "JPA-backed AuctionHub product catalog migrated from Day 28/29 in-memory storage")
@RestController
@RequestMapping("/api/v1/auctionhub/products")
public class AuctionProductController {

    private final AuctionProductRepository repository;

    public AuctionProductController(AuctionProductRepository repository) {
        this.repository = repository;
    }

    public record CreateProductRequest(
            @NotNull @Positive Long sellerId,
            @NotBlank String name,
            @NotBlank String description,
            @NotBlank String category,
            @NotNull @Positive BigDecimal startingPrice,
            @NotNull @Positive BigDecimal reservePrice
    ) {}

    @Operation(summary = "List persisted AuctionHub products")
    @GetMapping
    public ResponseEntity<List<AuctionProduct>> getAll(@RequestParam(required = false) String category) {
        List<AuctionProduct> products = (category == null || category.isBlank())
                ? repository.findAll()
                : repository.findByCategoryIgnoreCase(category.trim());
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Persist a new AuctionHub product")
    @PostMapping
    public ResponseEntity<AuctionProduct> create(@Valid @RequestBody CreateProductRequest request) {
        if (request.reservePrice().compareTo(request.startingPrice()) < 0) {
            throw new IllegalArgumentException("Reserve price must not be below starting price");
        }
        AuctionProduct saved = repository.save(new AuctionProduct(
                request.sellerId(),
                request.name().trim(),
                request.description().trim(),
                request.category().trim(),
                request.startingPrice(),
                request.reservePrice(),
                "PENDING_REVIEW"
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
