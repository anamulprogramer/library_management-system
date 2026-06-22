package com.library.repository;

import com.library.exception.BookNotFoundException;
import com.library.exception.LibraryException;
import com.library.model.Book;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BookRepository Tests")
class BookRepositoryTest {

    private BookRepository repository;
    private Book book1, book2;

    @BeforeEach
    void setUp() {
        repository = new BookRepository();
        book1 = new Book("ISBN-001", "Clean Code", "Robert Martin", "Technology", 3, 2008);
        book2 = new Book("ISBN-002", "The Pragmatic Programmer", "Andy Hunt", "Technology", 2, 1999);
        repository.addBook(book1);
        repository.addBook(book2);
    }

    @Test
    @DisplayName("Should add and retrieve a book")
    void testAddAndFind() {
        Book found = repository.findByIsbn("ISBN-001");
        assertEquals(book1, found);
    }

    @Test
    @DisplayName("Should throw when ISBN not found")
    void testFindNotFound() {
        assertThrows(BookNotFoundException.class, () -> repository.findByIsbn("NONEXISTENT"));
    }

    @Test
    @DisplayName("Should throw when adding duplicate ISBN")
    void testDuplicateAdd() {
        assertThrows(LibraryException.class, () -> repository.addBook(book1));
    }

    @Test
    @DisplayName("Should list all books")
    void testFindAll() {
        List<Book> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    @DisplayName("Should search books by partial title")
    void testFindByTitle() {
        List<Book> results = repository.findByTitle("clean");
        assertEquals(1, results.size());
        assertEquals("Clean Code", results.get(0).getTitle());
    }

    @Test
    @DisplayName("Should search books by author")
    void testFindByAuthor() {
        List<Book> results = repository.findByAuthor("martin");
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Should search books by genre")
    void testFindByGenre() {
        List<Book> results = repository.findByGenre("Technology");
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Should return available books only")
    void testFindAvailable() {
        book1.checkout();
        book1.checkout();
        book1.checkout(); // all 3 copies checked out
        repository.updateBook(book1);

        List<Book> available = repository.findAvailableBooks();
        assertEquals(1, available.size());
        assertTrue(available.stream().noneMatch(b -> b.getIsbn().equals("ISBN-001")));
    }

    @Test
    @DisplayName("Should remove a book")
    void testRemoveBook() {
        repository.removeBook("ISBN-001");
        assertEquals(1, repository.count());
        assertThrows(BookNotFoundException.class, () -> repository.findByIsbn("ISBN-001"));
    }

    @Test
    @DisplayName("Should throw when removing non-existent book")
    void testRemoveNotFound() {
        assertThrows(BookNotFoundException.class, () -> repository.removeBook("NONEXISTENT"));
    }

    @Test
    @DisplayName("existsByIsbn should return correct value")
    void testExistsById() {
        assertTrue(repository.existsByIsbn("ISBN-001"));
        assertFalse(repository.existsByIsbn("NONEXISTENT"));
    }

    @Test
    @DisplayName("Count should reflect current state")
    void testCount() {
        assertEquals(2, repository.count());
        repository.removeBook("ISBN-002");
        assertEquals(1, repository.count());
    }
}
