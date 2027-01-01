package com.hubc.app;

public class Rental {

    public static final int ACTIVE = 0;
    public static final int DUE_SOON = 1;
    public static final int RETURNED = 2;

    private final String title;
    private final String author;
    private final String category;
    private final int weeks;
    private final int totalPrice;
    private final int status;
    private final String dueText;
    private final int imageResId;

    public Rental(String title, String author, String category,
                  int weeks, int totalPrice, int status, String dueText, int imageResId) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.weeks = weeks;
        this.totalPrice = totalPrice;
        this.status = status;
        this.dueText = dueText;
        this.imageResId = imageResId;
    }

    public Rental(String title, String author, String category,
                  int weeks, int totalPrice, int status, String dueText) {
        this(title, author, category, weeks, totalPrice, status, dueText, 0);
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getWeeks() { return weeks; }
    public int getTotalPrice() { return totalPrice; }
    public int getStatus() { return status; }
    public String getDueText() { return dueText; }
    public int getImageResId() { return imageResId; }

    // Active tab = rentals that are not returned yet
    public boolean isActive() { return status != RETURNED; }
}