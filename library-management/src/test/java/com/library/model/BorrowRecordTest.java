package com.library.model;

import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BorrowRecord Model Tests")
class BorrowRecordTest {

    private BorrowRecord record;

    @BeforeEach
    void setUp() {
        record = new BorrowRecord("M001", "978-0-06-112008-4");
    }

    @Test
    @DisplayName("Should create a valid borrow record")
    void testRecordCreation() {
        assertNotNull(record.getRecordId());
        assertEquals("M001", record.getMemberId());
        assertEquals("978-0-06-112008-4", record.getBookIsbn());
        assertEquals(LocalDate.now(), record.getBorrowDate());
        assertEquals(LocalDate.now().plusDays(14), record.getDueDate());
        assertEquals(BorrowRecord.BorrowStatus.BORROWED, record.getStatus());
        assertEquals(0.0, record.getFineAmount());
    }

    @Test
    @DisplayName("Should not be overdue when just borrowed")
    void testNotOverdueWhenNew() {
        assertFalse(record.isOverdue());
    }

    @Test
    @DisplayName("Should be overdue when due date has passed")
    void testOverdueRecord() {
        BorrowRecord overdueRecord = new BorrowRecord("M001", "ISBN001",
                LocalDate.now().minusDays(20));
        assertTrue(overdueRecord.isOverdue());
    }

    @Test
    @DisplayName("Fine calculation should be 0 for on-time return")
    void testNoFineForOnTimeReturn() {
        record.markAsReturned();
        assertEquals(0.0, record.getFineAmount());
        assertEquals(BorrowRecord.BorrowStatus.RETURNED, record.getStatus());
    }

    @Test
    @DisplayName("Fine calculation for overdue return")
    void testFineForOverdueReturn() {
        // Borrow 20 days ago (14-day limit → 6 days overdue)
        BorrowRecord overdueRecord = new BorrowRecord("M001", "ISBN001",
                LocalDate.now().minusDays(20));
        overdueRecord.markAsReturned();

        // 6 overdue days × 5.0 BDT = 30.0 BDT
        assertEquals(30.0, overdueRecord.getFineAmount(), 0.01);
    }

    @Test
    @DisplayName("calculateFine for currently borrowed overdue record")
    void testCurrentFineCalculation() {
        BorrowRecord overdueRecord = new BorrowRecord("M001", "ISBN001",
                LocalDate.now().minusDays(20));
        double fine = overdueRecord.calculateFine();
        assertEquals(30.0, fine, 0.01);
    }

    @Test
    @DisplayName("markAsReturned should set return date and status")
    void testMarkAsReturned() {
        record.markAsReturned();
        assertNotNull(record.getReturnDate());
        assertEquals(LocalDate.now(), record.getReturnDate());
        assertEquals(BorrowRecord.BorrowStatus.RETURNED, record.getStatus());
    }

    @Test
    @DisplayName("updateStatus should mark overdue records")
    void testUpdateStatus() {
        BorrowRecord overdueRecord = new BorrowRecord("M001", "ISBN001",
                LocalDate.now().minusDays(20));
        overdueRecord.updateStatus();
        assertEquals(BorrowRecord.BorrowStatus.OVERDUE, overdueRecord.getStatus());
    }

    @Test
    @DisplayName("Record IDs should be unique")
    void testUniqueIds() {
        BorrowRecord r1 = new BorrowRecord("M001", "ISBN001");
        BorrowRecord r2 = new BorrowRecord("M001", "ISBN002");
        assertNotEquals(r1.getRecordId(), r2.getRecordId());
    }
}
