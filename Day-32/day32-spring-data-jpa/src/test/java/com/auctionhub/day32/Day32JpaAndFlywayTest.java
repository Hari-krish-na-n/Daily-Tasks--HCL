package com.auctionhub.day32;

import com.auctionhub.day32.auctionhub.AuctionProduct;
import com.auctionhub.day32.auctionhub.AuctionProductRepository;
import com.auctionhub.day32.books.entity.Book;
import com.auctionhub.day32.books.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class Day32JpaAndFlywayTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuctionProductRepository auctionProductRepository;

    @Test
    void flywayMigrationsSeedBooksAndAuctionProducts() {
        List<Book> books = bookRepository.findAll();
        assertEquals(3, books.size());
        assertTrue(bookRepository.existsByIsbn("9780134685991"));
        assertFalse(bookRepository.existsByIsbn("9999999999999"));

        List<AuctionProduct> products = auctionProductRepository.findAll();
        assertEquals(2, products.size());
    }

    @Test
    void derivedJpqlAndNativeQueriesWork() {
        assertEquals(1, bookRepository.findByTitleContainingIgnoreCase("effective").size());
        assertEquals(1, bookRepository.findByAuthorContainingIgnoreCase("bloch").size());
        assertEquals(1, bookRepository.findByCategoryIgnoreCase("spring").size());
        assertEquals(2, bookRepository.findBooksUpToPrice(new BigDecimal("50.00")).size());
        assertEquals(1L, bookRepository.countBooksByCategoryNative("programming"));
    }

    @Test
    void crudEndpointsAndErrorHandlingWorkWithJpa() throws Exception {
        String createPayload = """
                {
                  "title": "Domain-Driven Design",
                  "author": "Eric Evans",
                  "isbn": "9780321125217",
                  "category": "Architecture",
                  "price": 59.99,
                  "publishedYear": 2003
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("9780321125217"));

        // Duplicate ISBN returns 409 Conflict ProblemDetail
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Partial update via PATCH
        mockMvc.perform(patch("/api/v1/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 58.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(58.00));

        // Missing book returns 404 ProblemDetail
        mockMvc.perform(get("/api/v1/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // Delete existing seeded book
        mockMvc.perform(delete("/api/v1/books/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void auctionHubProductEndpointPersistsToDatabase() throws Exception {
        mockMvc.perform(get("/api/v1/auctionhub/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        String newProduct = """
                {
                  "sellerId": 102,
                  "name": "Antique Pocket Compass",
                  "description": "Brass maritime compass",
                  "category": "Antiques",
                  "startingPrice": 2000.00,
                  "reservePrice": 6000.00
                }
                """;

        mockMvc.perform(post("/api/v1/auctionhub/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newProduct))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Antique Pocket Compass"))
                .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));
    }
}
