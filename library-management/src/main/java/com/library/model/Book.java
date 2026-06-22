package com.library.model;

import java.util.Objects;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private int totalCopies;
    private int availableCopies;
    private int publishedYear;

    public Book(String isbn, String title, String author, String genre, int totalCopies, int publishedYear) {
        if (isbn == null || isbn.trim().isEmpty()) throw new IllegalArgumentException("ISBN cannot be empty");
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title cannot be empty");
        if (author == null || author.trim().isEmpty()) throw new IllegalArgumentException("Author cannot be empty");
        if (totalCopies < 1) throw new IllegalArgumentException("Total copies must be at least 1");

        this.isbn = isbn.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.publishedYear = publishedYear;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public int getPublishedYear() { return publishedYear; }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Title cannot be empty");
        this.title = title.trim();
    }
    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) throw new IllegalArgumentException("Author cannot be empty");
        this.author = author.trim();
    }
    public void setGenre(String genre) { this.genre = genre; }
    public void setPublishedYear(int year) { this.publishedYear = year; }

    public boolean isAvailable() { return availableCopies > 0; }

    public boolean checkout() {
        if (availableCopies <= 0) return false;
        availableCopies--;
        return true;
    }

    public boolean returnBook() {
        if (availableCopies >= totalCopies) return false;
        availableCopies++;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        Book book = (Book) o;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() { return Objects.hash(isbn); }

    @Override
    public String toString() {
        return String.format("Book{isbn='%s', title='%s', author='%s', genre='%s', available=%d/%d, year=%d}",
                isbn, title, author, genre, availableCopies, totalCopies, publishedYear);
    }
}
