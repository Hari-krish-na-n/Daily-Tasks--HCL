package com.auctionhub.day30.books.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Book {

    private Long id;
    private Long authorId;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private BigDecimal price;
    private Integer publishedYear;
    private String publisherEmail;
    private LocalDate promotionEndDate;

    public Book(Long id, Long authorId, String title, String author, String isbn,
                String category, BigDecimal price, Integer publishedYear,
                String publisherEmail, LocalDate promotionEndDate) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.price = price;
        this.publishedYear = publishedYear;
        this.publisherEmail = publisherEmail;
        this.promotionEndDate = promotionEndDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getPublishedYear() { return publishedYear; }
    public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }
    public String getPublisherEmail() { return publisherEmail; }
    public void setPublisherEmail(String publisherEmail) { this.publisherEmail = publisherEmail; }
    public LocalDate getPromotionEndDate() { return promotionEndDate; }
    public void setPromotionEndDate(LocalDate promotionEndDate) { this.promotionEndDate = promotionEndDate; }
}
