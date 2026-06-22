package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LibraryManager Integration Tests")
class LibraryManagerIntegrationTest {

    private LibraryManager library;

    @BeforeEach
    void setUp() {
        library = new LibraryManager();

        // Seed books
        library.addBook("ISBN-001", "Clean Code", "Robert Martin", "Technology", 3, 2008);
        library.addBook("ISBN-002", "1984", "George Orwell", "Dystopian", 1, 1949);
        library.addBook("ISBN-003", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 2, 1925);

        // Seed members
        library.registerMember("M001", "Rahim Uddin", "rahim@test.com", "01711",
                Member.MembershipType.STANDARD);
        library.registerMember("M002", "Sumaiya Akter", "sumaiya@test.com", "01712",
                Member.MembershipType.PREMIUM);
        library.registerMember("M003", "Karim Hossain", "karim@test.com", "01713",
                Member.MembershipType.BASIC);
    }

    // ── Full borrow/return lifecycle ─────────────────────────────────────────

    @Test
    @DisplayName("Full borrow and return workflow should succeed")
    void testFullBorrowReturnWorkflow() {
        BorrowRecord borrow = library.borrowBook("M001", "ISBN-001");
        assertNotNull(borrow);
        assertEquals(1, library.getMemberBorrows("M001").size());

        Book bookAfterBorrow = library.findBook("ISBN-001");
        assertEquals(2, bookAfterBorrow.getAvailableCopies());

        BorrowRecord returned = library.returnBook("M001", "ISBN-001");
        assertEquals(BorrowRecord.BorrowStatus.RETURNED, returned.getStatus());
        assertEquals(0, library.getMemberBorrows("M001").size());

        Book bookAfterReturn = library.findBook("ISBN-001");
        assertEquals(3, bookAfterReturn.getAvailableCopies());
    }

    @Test
    @DisplayName("Multiple members borrowing same book should work")
    void testMultipleMembersBorrowSameBook() {
        library.borrowBook("M001", "ISBN-001");
        library.borrowBook("M002", "ISBN-001");
        library.borrowBook("M003", "ISBN-001");

        Book book = library.findBook("ISBN-001");
        assertEquals(0, book.getAvailableCopies());
        assertFalse(book.isAvailable());
    }

    @Test
    @DisplayName("Borrowing last copy should make book unavailable")
    void testBorrowLastCopy() {
        library.borrowBook("M001", "ISBN-002"); // only 1 copy

        Book book = library.findBook("ISBN-002");
        assertFalse(book.isAvailable());

        // Another member trying to borrow should fail
        assertThrows(LibraryException.class, () -> library.borrowBook("M002", "ISBN-002"));
    }

    @Test
    @DisplayName("Returning last copy should make book available again")
    void testReturnMakesBookAvailable() {
        library.borrowBook("M001", "ISBN-002");
        library.returnBook("M001", "ISBN-002");

        Book book = library.findBook("ISBN-002");
        assertTrue(book.isAvailable());
    }

    // ── Member borrowing limits ──────────────────────────────────────────────

    @Test
    @DisplayName("BASIC member (limit 2) should be blocked after 2 borrows")
    void testBasicMemberLimit() {
        library.addBook("ISBN-004", "Book4", "Author", "Genre", 1, 2021);
        library.borrowBook("M003", "ISBN-001");
        library.borrowBook("M003", "ISBN-002");
        assertThrows(LibraryException.class, () -> library.borrowBook("M003", "ISBN-003"));
    }

    @Test
    @DisplayName("STANDARD member (limit 5) should allow up to 5 borrows")
    void testStandardMemberLimit() {
        library.addBook("ISBN-B1", "B1", "A1", "G", 1, 2020);
        library.addBook("ISBN-B2", "B2", "A2", "G", 1, 2020);

        library.borrowBook("M001", "ISBN-001");
        library.borrowBook("M001", "ISBN-002");
        library.borrowBook("M001", "ISBN-003");
        library.borrowBook("M001", "ISBN-B1");
        library.borrowBook("M001", "ISBN-B2");
        assertEquals(5, library.getMemberBorrows("M001").size());
    }

    // ── Search functionality ─────────────────────────────────────────────────

    @Test
    @DisplayName("searchBooks should find by title or author")
    void testSearchBooks() {
        List<Book> results = library.searchBooks("Orwell");
        assertEquals(1, results.size());
        assertEquals("1984", results.get(0).getTitle());
    }

    @Test
    @DisplayName("listAvailableBooks should exclude fully borrowed books")
    void testListAvailableBooks() {
        library.borrowBook("M001", "ISBN-002"); // exhaust single copy

        List<Book> available = library.listAvailableBooks();
        assertTrue(available.stream().noneMatch(b -> b.getIsbn().equals("ISBN-002")));
        assertEquals(2, available.size());
    }

    // ── Statistics ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Library stats should reflect current state")
    void testLibraryStats() {
        library.borrowBook("M001", "ISBN-001");
        // Just verifying no exceptions thrown
        assertDoesNotThrow(() -> library.printLibraryStats());
    }

    @Test
    @DisplayName("getMemberFines should return 0 for new borrows")
    void testNoFinesForNewBorrows() {
        library.borrowBook("M001", "ISBN-001");
        library.returnBook("M001", "ISBN-001");
        assertEquals(0.0, library.getMemberFines("M001"), 0.01);
    }

    // ── Duplicate prevention ─────────────────────────────────────────────────

    @Test
    @DisplayName("Should prevent duplicate member email registration")
    void testDuplicateEmailPrevented() {
        assertThrows(LibraryException.class, () ->
                library.registerMember("M999", "Another User", "rahim@test.com", "000",
                        Member.MembershipType.BASIC));
    }

    @Test
    @DisplayName("Member cannot borrow same book twice concurrently")
    void testCannotBorrowSameBookTwice() {
        library.borrowBook("M001", "ISBN-001");
        assertThrows(LibraryException.class, () -> library.borrowBook("M001", "ISBN-001"));
    }
}
