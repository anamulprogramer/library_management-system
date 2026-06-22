package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.repository.BookRepository;

import java.util.List;

public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book addBook(String isbn, String title, String author, String genre, int totalCopies, int publishedYear) {
        Book book = new Book(isbn, title, author, genre, totalCopies, publishedYear);
        bookRepository.addBook(book);
        return book;
    }

    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Search title cannot be empty");
        return bookRepository.findByTitle(title);
    }

    public List<Book> searchByAuthor(String author) {
        if (author == null || author.trim().isEmpty()) throw new IllegalArgumentException("Search author cannot be empty");
        return bookRepository.findByAuthor(author);
    }

    public List<Book> searchByGenre(String genre) {
        return bookRepository.findByGenre(genre);
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailableBooks();
    }

    public Book updateBook(String isbn, String newTitle, String newAuthor, String newGenre, int newYear) {
        Book book = bookRepository.findByIsbn(isbn);
        if (newTitle != null && !newTitle.trim().isEmpty()) book.setTitle(newTitle);
        if (newAuthor != null && !newAuthor.trim().isEmpty()) book.setAuthor(newAuthor);
        if (newGenre != null) book.setGenre(newGenre);
        if (newYear > 0) book.setPublishedYear(newYear);
        bookRepository.updateBook(book);
        return book;
    }

    public void removeBook(String isbn) {
        Book book = bookRepository.findByIsbn(isbn);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new LibraryException("Cannot remove book — some copies are currently borrowed");
        }
        bookRepository.removeBook(isbn);
    }

    public int getTotalBookCount() {
        return bookRepository.count();
    }
}
