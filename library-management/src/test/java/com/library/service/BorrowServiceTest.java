package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.MemberRepository;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BorrowService Tests")
class BorrowServiceTest {

    private BorrowService borrowService;
    private BookRepository bookRepo;
    private MemberRepository memberRepo;
    private BorrowRecordRepository recordRepo;
    private BookService bookService;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        bookRepo = new BookRepository();
        memberRepo = new MemberRepository();
        recordRepo = new BorrowRecordRepository();

        bookService = new BookService(bookRepo);
        memberService = new MemberService(memberRepo);
        borrowService = new BorrowService(recordRepo, bookRepo, memberRepo);

        bookService.addBook("ISBN-001", "Clean Code", "Robert Martin", "Technology", 2, 2008);
        bookService.addBook("ISBN-002", "1984", "George Orwell", "Dystopian", 1, 1949);

        memberService.registerMember("M001", "Rahim", "rahim@test.com", "01711",
                Member.MembershipType.STANDARD);
        memberService.registerMember("M002", "Sumaiya", "sumaiya@test.com", "01712",
                Member.MembershipType.BASIC);
    }

    @Test
    @DisplayName("Should successfully borrow a book")
    void testBorrowBook() {
        BorrowRecord record = borrowService.borrowBook("M001", "ISBN-001");

        assertNotNull(record);
        assertEquals("M001", record.getMemberId());
        assertEquals("ISBN-001", record.getBookIsbn());
        assertEquals(BorrowRecord.BorrowStatus.BORROWED, record.getStatus());
    }

    @Test
    @DisplayName("Available copies should decrease after borrow")
    void testAvailabilityDecreasesAfterBorrow() {
        borrowService.borrowBook("M001", "ISBN-001");
        assertEquals(1, bookRepo.findByIsbn("ISBN-001").getAvailableCopies());
    }

    @Test
    @DisplayName("Should throw when borrowing unavailable book")
    void testBorrowUnavailableBook() {
        borrowService.borrowBook("M001", "ISBN-002"); // exhaust 1 copy
        assertThrows(LibraryException.class, () -> borrowService.borrowBook("M002", "ISBN-002"));
    }

    @Test
    @DisplayName("Should throw when member has already borrowed same book")
    void testBorrowSameBookTwice() {
        borrowService.borrowBook("M001", "ISBN-001");
        assertThrows(LibraryException.class, () -> borrowService.borrowBook("M001", "ISBN-001"));
    }

    @Test
    @DisplayName("BASIC member cannot borrow more than 2 books")
    void testBasicMemberBorrowLimit() {
        bookService.addBook("ISBN-003", "Book 3", "Author 3", "Genre", 1, 2020);
        borrowService.borrowBook("M002", "ISBN-001");
        borrowService.borrowBook("M002", "ISBN-002");

        // 3rd borrow should fail
        assertThrows(LibraryException.class, () -> borrowService.borrowBook("M002", "ISBN-003"));
    }

    @Test
    @DisplayName("Should throw when inactive member tries to borrow")
    void testInactiveMemberBorrow() {
        memberService.deactivateMember("M001");
        assertThrows(LibraryException.class, () -> borrowService.borrowBook("M001", "ISBN-001"));
    }

    @Test
    @DisplayName("Should successfully return a book")
    void testReturnBook() {
        borrowService.borrowBook("M001", "ISBN-001");
        BorrowRecord returned = borrowService.returnBook("M001", "ISBN-001");

        assertEquals(BorrowRecord.BorrowStatus.RETURNED, returned.getStatus());
        assertNotNull(returned.getReturnDate());
    }

    @Test
    @DisplayName("Available copies should increase after return")
    void testAvailabilityIncreasesAfterReturn() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.returnBook("M001", "ISBN-001");
        assertEquals(2, bookRepo.findByIsbn("ISBN-001").getAvailableCopies());
    }

    @Test
    @DisplayName("Should throw when returning a non-borrowed book")
    void testReturnNonBorrowedBook() {
        assertThrows(LibraryException.class, () -> borrowService.returnBook("M001", "ISBN-001"));
    }

    @Test
    @DisplayName("getMemberActiveRecords should return only active borrows")
    void testGetMemberActiveRecords() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.borrowBook("M001", "ISBN-002");
        borrowService.returnBook("M001", "ISBN-001");

        List<BorrowRecord> active = borrowService.getMemberActiveRecords("M001");
        assertEquals(1, active.size());
        assertEquals("ISBN-002", active.get(0).getBookIsbn());
    }

    @Test
    @DisplayName("getMemberBorrowHistory should return all records")
    void testGetMemberBorrowHistory() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.borrowBook("M001", "ISBN-002");
        borrowService.returnBook("M001", "ISBN-001");

        List<BorrowRecord> history = borrowService.getMemberBorrowHistory("M001");
        assertEquals(2, history.size());
    }

    @Test
    @DisplayName("calculateMemberFines should return 0 for on-time returns")
    void testNoFinesForOnTimeReturn() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.returnBook("M001", "ISBN-001");

        double fines = borrowService.calculateMemberFines("M001");
        assertEquals(0.0, fines, 0.01);
    }

    @Test
    @DisplayName("getActiveBorrowCountForMember should return correct count")
    void testActiveBorrowCount() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.borrowBook("M001", "ISBN-002");

        assertEquals(2, borrowService.getActiveBorrowCountForMember("M001"));

        borrowService.returnBook("M001", "ISBN-001");
        assertEquals(1, borrowService.getActiveBorrowCountForMember("M001"));
    }

    @Test
    @DisplayName("getAllActiveBorrows should return all active borrow records")
    void testGetAllActiveBorrows() {
        borrowService.borrowBook("M001", "ISBN-001");
        borrowService.borrowBook("M002", "ISBN-002");

        List<BorrowRecord> all = borrowService.getAllActiveBorrows();
        assertEquals(2, all.size());
    }
}
