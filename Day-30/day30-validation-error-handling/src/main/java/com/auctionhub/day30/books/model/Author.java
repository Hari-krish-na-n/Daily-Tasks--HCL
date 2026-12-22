package com.auctionhub.day30.books.model;

public class Author {

    private Long id;
    private String name;
    private String country;

    public Author(Long id, String name, String country) {
        this.id = id;
        this.name = name;
        this.country = country;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCountry() { return country; }
}
