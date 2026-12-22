package com.auctionhub.day30;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(Day30BooksAndErrorHandlingTest.TestBoomController.class)
class Day30BooksAndErrorHandlingTest {

    @RestController
    static class TestBoomController {
        @GetMapping("/api/v1/test-boom")
        public String boom() {
            throw new IllegalStateException("Sensitive internal database detail");
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createBookWithValidInputReturns201() throws Exception {
        String payload = """
                {
                  "authorId": 1,
                  "title": "Domain-Driven Design",
                  "author": "Eric Evans",
                  "isbn": "978-0-321-12521-7",
                  "category": "Architecture",
                  "price": 59.99,
                  "publishedYear": 2003,
                  "publisherEmail": "contact@informit.com",
                  "promotionEndDate": "2030-12-31"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Domain-Driven Design"));
    }

    @Test
    void createBookWithInvalidFieldsReturns400ProblemDetail() throws Exception {
        String payload = """
                {
                  "title": "",
                  "author": "",
                  "isbn": "9780134685999",
                  "category": "A",
                  "price": -10,
                  "publishedYear": 1200,
                  "publisherEmail": "not-an-email",
                  "promotionEndDate": "2020-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.instance").value("/api/v1/books"))
                .andExpect(jsonPath("$.errors", hasKey("title")))
                .andExpect(jsonPath("$.errors", hasKey("isbn")))
                .andExpect(jsonPath("$.errors", hasKey("price")))
                .andExpect(jsonPath("$.errors", hasKey("publisherEmail")))
                .andExpect(jsonPath("$.errors", hasKey("promotionEndDate")));
    }

    @Test
    void malformedJsonReturns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed Request Body"));
    }

    @Test
    void pathConstraintViolationReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/books/-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Constraint Violation"))
                .andExpect(jsonPath("$.errors", hasKey("id")));
    }

    @Test
    void missingBookReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/books/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    @Test
    void duplicateIsbnReturns409ProblemDetail() throws Exception {
        String payload = """
                {
                  "authorId": 1,
                  "title": "Duplicate Effective Java",
                  "author": "Joshua Bloch",
                  "isbn": "9780134685991",
                  "category": "Programming",
                  "price": 50.00,
                  "publishedYear": 2018
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Duplicate ISBN"));
    }

    @Test
    void unsupportedMethodAndMediaTypeReturn405And415() throws Exception {
        mockMvc.perform(post("/api/v1/authors"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void unexpectedExceptionReturns500WithoutStackTrace() throws Exception {
        mockMvc.perform(get("/api/v1/test-boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(content().string(not(containsString("Sensitive internal database detail"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))));
    }

    @Test
    void validationGroupsDifferentiateCreateUpdateAndPatch() throws Exception {
        // UpdateGroup requires id
        String updateWithoutId = """
                {
                  "title": "Spring Boot 3",
                  "author": "Craig Walls",
                  "isbn": "9781617294945",
                  "category": "Spring",
                  "price": 45.00,
                  "publishedYear": 2024
                }
                """;
        mockMvc.perform(put("/api/v1/books/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateWithoutId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasKey("id")));

        // PatchGroup allows partial price-only update
        mockMvc.perform(patch("/api/v1/books/groups/101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\": 62.50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(62.50));
    }
}
