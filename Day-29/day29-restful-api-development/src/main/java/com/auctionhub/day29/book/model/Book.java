package com.auctionhub.day29.book.model;

import java.math.BigDecimal;

/**
 * In-memory Book model associated with an Author via authorId for nested resource routes.
 */
public class Book {

    private Long id;
    private Long authorId;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private BigDecimal price;
    private Integer publishedYear;

    public Book(Long id, Long authorId, String title, String author, String isbn,
                String category, BigDecimal price, Integer publishedYear) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.price = price;
        this.publishedYear = publishedYear;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }
}
