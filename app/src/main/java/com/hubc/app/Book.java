package com.hubc.app;

public class Book {
    private final String title;
    private final String author;
    private final String category;
    private final int pricePerWeek;
    private final boolean available;

    public Book(String title, String author, String category,
                int pricePerWeek, boolean available) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.pricePerWeek = pricePerWeek;
        this.available = available;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getPricePerWeek() { return pricePerWeek; }
    public boolean isAvailable() { return available; }
}