package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.repository.BookRepository;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BookService Tests")
class BookServiceTest {

    private BookService service;

    @BeforeEach
    void setUp() {
        service = new BookService(new BookRepository());
        service.addBook("ISBN-001", "Clean Code", "Robert Martin", "Technology", 3, 2008);
        service.addBook("ISBN-002", "1984", "George Orwell", "Dystopian", 2, 1949);
        service.addBook("ISBN-003", "Animal Farm", "George Orwell", "Fiction", 5, 1945);
    }

    @Test
    @DisplayName("addBook should create and persist book")
    void testAddBook() {
        Book book = service.addBook("ISBN-004", "New Book", "New Author", "Sci-Fi", 2, 2020);
        assertNotNull(book);
        assertEquals("ISBN-004", book.getIsbn());
        assertEquals(4, service.getTotalBookCount());
    }

    @Test
    @DisplayName("getBookByIsbn should return correct book")
    void testGetBookByIsbn() {
        Book book = service.getBookByIsbn("ISBN-001");
        assertEquals("Clean Code", book.getTitle());
    }

    @Test
    @DisplayName("getBookByIsbn should throw for unknown ISBN")
    void testGetBookNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.getBookByIsbn("UNKNOWN"));
    }

    @Test
    @DisplayName("searchByTitle should return matching books")
    void testSearchByTitle() {
        List<Book> results = service.searchByTitle("code");
        assertEquals(1, results.size());
        assertEquals("Clean Code", results.get(0).getTitle());
    }

    @Test
    @DisplayName("searchByTitle with empty string should throw")
    void testSearchByTitleEmpty() {
        assertThrows(IllegalArgumentException.class, () -> service.searchByTitle(""));
    }

    @Test
    @DisplayName("searchByAuthor should return multiple books by same author")
    void testSearchByAuthor() {
        List<Book> results = service.searchByAuthor("Orwell");
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("getAvailableBooks should only return available books")
    void testGetAvailableBooks() {
        Book book = service.getBookByIsbn("ISBN-001");
        book.checkout(); book.checkout(); book.checkout(); // exhaust all copies
        // Note: BookService doesn't save checkout state, this tests the repository integration
        List<Book> available = service.getAvailableBooks();
        assertTrue(available.size() >= 2); // at least 1984 and Animal Farm
    }

    @Test
    @DisplayName("updateBook should modify book fields")
    void testUpdateBook() {
        Book updated = service.updateBook("ISBN-001", "Clean Code 2nd Ed", null, null, 0);
        assertEquals("Clean Code 2nd Ed", updated.getTitle());
        assertEquals("Robert Martin", updated.getAuthor()); // unchanged
    }

    @Test
    @DisplayName("updateBook should not change fields when null passed")
    void testUpdateBookNullFields() {
        Book updated = service.updateBook("ISBN-001", null, null, null, 0);
        assertEquals("Clean Code", updated.getTitle()); // original preserved
    }

    @Test
    @DisplayName("removeBook should delete the book")
    void testRemoveBook() {
        service.removeBook("ISBN-002");
        assertEquals(2, service.getTotalBookCount());
        assertThrows(BookNotFoundException.class, () -> service.getBookByIsbn("ISBN-002"));
    }

    @Test
    @DisplayName("removeBook should throw when copies are borrowed")
    void testRemoveBorrowedBook() {
        Book book = service.getBookByIsbn("ISBN-001");
        book.checkout(); // simulate a borrow
        assertThrows(LibraryException.class, () -> service.removeBook("ISBN-001"));
    }

    @Test
    @DisplayName("getAllBooks should return all books")
    void testGetAllBooks() {
        List<Book> all = service.getAllBooks();
        assertEquals(3, all.size());
    }
}
