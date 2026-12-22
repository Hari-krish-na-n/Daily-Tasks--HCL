package com.auctionhub.day31.auctionhub;

import com.auctionhub.day31.config.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Tag(name = "AuctionHub", description = "AuctionHub API contract documented with OpenAPI 3.0 and Bearer JWT security")
@RestController
@RequestMapping("/api/v1/auctionhub")
public class AuctionHubController {

    public record RegisterRequest(@NotBlank String username, @Email @NotBlank String email, @NotBlank String role) {}
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record ProductRequest(@NotNull @Positive Long sellerId, @NotBlank String productName,
                                 @NotNull @Positive BigDecimal startingPrice, @NotNull @Positive BigDecimal reservePrice) {}
    public record ReviewRequest(@NotBlank String decision, String note) {}
    public record ScheduleRequest(@NotNull @Positive Long productId, @NotBlank String startTime, @NotBlank String endTime) {}
    public record BidRequest(@NotNull @Positive Long auctionId, @NotNull @Positive Long bidderId,
                             @NotNull @Positive BigDecimal amount) {}
    public record PaymentRequest(@NotNull @Positive Long auctionId, @NotNull @Positive Long buyerId,
                                 @NotNull @Positive BigDecimal amount, @NotBlank String method) {}

    @Operation(summary = "Register user", description = "Public endpoint to register a SELLER or BIDDER account.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/auth/register")
    public ResponseEntity<Map<String, Object>> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"username\":\"krishna_b\",\"email\":\"krishna@auctionhub.com\",\"role\":\"BIDDER\"}")))
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("username", request.username(), "role", request.role(), "status", "REGISTERED"));
    }

    @Operation(summary = "User login", description = "Public endpoint returning a sample JWT bearer token format.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Authenticated")})
    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"username\":\"krishna_b\",\"password\":\"secret123\"}")))
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(Map.of("tokenType", "Bearer", "accessToken", "demo-jwt-token-placeholder", "username", request.username()));
    }

    @Operation(summary = "Submit product for auction", description = "Requires role SELLER.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> submitProduct(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"sellerId\":101,\"productName\":\"Vintage Watch\",\"startingPrice\":5000,\"reservePrice\":15000}")))
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("productName", request.productName(), "status", "PENDING_ADMIN_REVIEW"));
    }

    @Operation(summary = "Admin product review", description = "Requires role ADMIN to approve or reject a submitted product.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @PatchMapping("/admin/products/{id}/review")
    public ResponseEntity<Map<String, Object>> reviewProduct(
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"decision\":\"APPROVED\",\"note\":\"Authentic item verified\"}")))
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(Map.of("productId", id, "decision", request.decision(), "reviewedAt", Instant.now().toString()));
    }

    @Operation(summary = "Schedule auction", description = "Requires role SELLER or ADMIN. Enforces 7-day advance scheduling.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @PostMapping("/auctions/schedule")
    public ResponseEntity<Map<String, Object>> scheduleAuction(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"productId\":1001,\"startTime\":\"2027-01-10T10:00:00\",\"endTime\":\"2027-01-12T10:00:00\"}")))
            @Valid @RequestBody ScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("productId", request.productId(), "status", "SCHEDULED"));
    }

    @Operation(summary = "Place a bid", description = "Requires role BIDDER.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @PostMapping("/bids")
    public ResponseEntity<Map<String, Object>> placeBid(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"auctionId\":1001,\"bidderId\":201,\"amount\":15500}")))
            @Valid @RequestBody BidRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("auctionId", request.auctionId(), "amount", request.amount(), "status", "ACCEPTED"));
    }

    @Operation(summary = "Get auction results", description = "Public read endpoint returning winner and settlement status.")
    @GetMapping("/auctions/{id}/results")
    public ResponseEntity<Map<String, Object>> getAuctionResults(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("auctionId", id, "status", "CLOSED", "winningBid", 25000));
    }

    @Operation(summary = "Process auction payment", description = "Requires role BIDDER.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @PostMapping("/payments")
    public ResponseEntity<Map<String, Object>> processPayment(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = "{\"auctionId\":1001,\"buyerId\":201,\"amount\":25000,\"method\":\"UPI\"}")))
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("auctionId", request.auctionId(), "amount", request.amount(), "status", "PAID"));
    }
}
