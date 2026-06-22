package com.library.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Book Model Tests")
class BookTest {

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book("978-0-06-112008-4", "To Kill a Mockingbird", "Harper Lee", "Fiction", 3, 1960);
    }

    @Test
    @DisplayName("Should create a valid book")
    void testBookCreation() {
        assertEquals("978-0-06-112008-4", book.getIsbn());
        assertEquals("To Kill a Mockingbird", book.getTitle());
        assertEquals("Harper Lee", book.getAuthor());
        assertEquals("Fiction", book.getGenre());
        assertEquals(3, book.getTotalCopies());
        assertEquals(3, book.getAvailableCopies());
        assertEquals(1960, book.getPublishedYear());
        assertTrue(book.isAvailable());
    }

    @Test
    @DisplayName("Should throw exception for blank ISBN")
    void testBlankIsbn() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("", "Title", "Author", "Genre", 1, 2020));
    }

    @Test
    @DisplayName("Should throw exception for null title")
    void testNullTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("123", null, "Author", "Genre", 1, 2020));
    }

    @Test
    @DisplayName("Should throw exception for zero copies")
    void testZeroCopies() {
        assertThrows(IllegalArgumentException.class,
                () -> new Book("123", "Title", "Author", "Genre", 0, 2020));
    }

    @Test
    @DisplayName("Checkout should decrease available copies")
    void testCheckout() {
        assertTrue(book.checkout());
        assertEquals(2, book.getAvailableCopies());
        assertTrue(book.isAvailable());
    }

    @Test
    @DisplayName("Multiple checkouts should work until all copies exhausted")
    void testMultipleCheckouts() {
        assertTrue(book.checkout());
        assertTrue(book.checkout());
        assertTrue(book.checkout());
        assertFalse(book.isAvailable());
        assertFalse(book.checkout()); // 4th checkout should fail
        assertEquals(0, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Return should increase available copies")
    void testReturn() {
        book.checkout();
        assertTrue(book.returnBook());
        assertEquals(3, book.getAvailableCopies());
    }

    @Test
    @DisplayName("Should not return more than total copies")
    void testOverReturn() {
        assertFalse(book.returnBook()); // No copies were borrowed
    }

    @Test
    @DisplayName("Should update title")
    void testSetTitle() {
        book.setTitle("New Title");
        assertEquals("New Title", book.getTitle());
    }

    @Test
    @DisplayName("Setting blank title should throw exception")
    void testSetBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> book.setTitle("  "));
    }

    @Test
    @DisplayName("Books with same ISBN should be equal")
    void testEquality() {
        Book book2 = new Book("978-0-06-112008-4", "Different Title", "Different Author", "Genre", 1, 2000);
        assertEquals(book, book2);
    }

    @Test
    @DisplayName("Books with different ISBN should not be equal")
    void testInequality() {
        Book book2 = new Book("000-0-00-000000-0", "To Kill a Mockingbird", "Harper Lee", "Fiction", 3, 1960);
        assertNotEquals(book, book2);
    }

    @Test
    @DisplayName("toString should include key fields")
    void testToString() {
        String str = book.toString();
        assertTrue(str.contains("978-0-06-112008-4"));
        assertTrue(str.contains("Harper Lee"));
    }
}
