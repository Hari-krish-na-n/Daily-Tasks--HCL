package com.auctionhub.day29.author.model;

/**
 * In-memory Author domain model linked 1:N with Book resources.
 */
public class Author {

    private Long id;
    private String name;
    private String country;
    private String bio;

    public Author(Long id, String name, String country, String bio) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.bio = bio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
