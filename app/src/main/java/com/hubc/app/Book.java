package com.hubc.app;

public class Book {
    private final String title;
    private final String author;
    private final String category;
    private final int pricePerWeek;
    private final boolean available;
    private final int imageResId;

    public Book(String title, String author, String category,
                int pricePerWeek, boolean available, int imageResId) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.pricePerWeek = pricePerWeek;
        this.available = available;
        this.imageResId = imageResId;
    }

    public Book(String title, String author, String category,
                int pricePerWeek, boolean available) {
        this(title, author, category, pricePerWeek, available, 0);
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getPricePerWeek() { return pricePerWeek; }
    public boolean isAvailable() { return available; }
    public int getImageResId() { return imageResId; }
}