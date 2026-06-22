package com.library.repository;

import com.library.model.Book;
import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;

import java.util.*;
import java.util.stream.Collectors;

public class BookRepository {
    private final Map<String, Book> books = new HashMap<>();

    public void addBook(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null");
        if (books.containsKey(book.getIsbn())) {
            throw new LibraryException("Book already exists with ISBN: " + book.getIsbn());
        }
        books.put(book.getIsbn(), book);
    }

    public Book findByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) throw new IllegalArgumentException("ISBN cannot be null");
        Book book = books.get(isbn.trim());
        if (book == null) throw new BookNotFoundException(isbn);
        return book;
    }

    public Optional<Book> findByIsbnOptional(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public List<Book> findByTitle(String title) {
        if (title == null) return Collections.emptyList();
        String lower = title.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Book> findByAuthor(String author) {
        if (author == null) return Collections.emptyList();
        String lower = author.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Book> findByGenre(String genre) {
        if (genre == null) return Collections.emptyList();
        return books.values().stream()
                .filter(b -> genre.equalsIgnoreCase(b.getGenre()))
                .collect(Collectors.toList());
    }

    public List<Book> findAvailableBooks() {
        return books.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
    }

    public void updateBook(Book book) {
        if (!books.containsKey(book.getIsbn())) throw new BookNotFoundException(book.getIsbn());
        books.put(book.getIsbn(), book);
    }

    public void removeBook(String isbn) {
        if (!books.containsKey(isbn)) throw new BookNotFoundException(isbn);
        books.remove(isbn);
    }

    public boolean existsByIsbn(String isbn) {
        return books.containsKey(isbn);
    }

    public int count() {
        return books.size();
    }

    public void clear() {
        books.clear();
    }
}
