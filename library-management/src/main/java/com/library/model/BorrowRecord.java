package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class BorrowRecord {
    private static int idCounter = 1;

    private String recordId;
    private String memberId;
    private String bookIsbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BorrowStatus status;
    private double fineAmount;

    private static final int DEFAULT_BORROW_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0; // BDT per day

    public enum BorrowStatus {
        BORROWED, RETURNED, OVERDUE
    }

    public BorrowRecord(String memberId, String bookIsbn) {
        this.recordId = "REC-" + (idCounter++);
        this.memberId = memberId;
        this.bookIsbn = bookIsbn;
        this.borrowDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(DEFAULT_BORROW_DAYS);
        this.status = BorrowStatus.BORROWED;
        this.fineAmount = 0.0;
    }

    // For testing with custom dates
    public BorrowRecord(String memberId, String bookIsbn, LocalDate borrowDate) {
        this(memberId, bookIsbn);
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(DEFAULT_BORROW_DAYS);
    }

    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getBookIsbn() { return bookIsbn; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BorrowStatus getStatus() { return status; }
    public double getFineAmount() { return fineAmount; }

    public boolean isOverdue() {
        return status == BorrowStatus.BORROWED && LocalDate.now().isAfter(dueDate);
    }

    public double calculateFine() {
        if (status == BorrowStatus.RETURNED && returnDate != null) {
            long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
            return overdueDays > 0 ? overdueDays * FINE_PER_DAY : 0.0;
        }
        if (status == BorrowStatus.BORROWED && LocalDate.now().isAfter(dueDate)) {
            long overdueDays = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
            return overdueDays * FINE_PER_DAY;
        }
        return 0.0;
    }

    public void markAsReturned() {
        this.returnDate = LocalDate.now();
        this.fineAmount = calculateFine();
        this.status = BorrowStatus.RETURNED;
    }

    public void updateStatus() {
        if (status == BorrowStatus.BORROWED && isOverdue()) {
            status = BorrowStatus.OVERDUE;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BorrowRecord)) return false;
        BorrowRecord that = (BorrowRecord) o;
        return Objects.equals(recordId, that.recordId);
    }

    @Override
    public int hashCode() { return Objects.hash(recordId); }

    @Override
    public String toString() {
        return String.format("BorrowRecord{id='%s', member='%s', isbn='%s', borrowed=%s, due=%s, status=%s, fine=%.2f}",
                recordId, memberId, bookIsbn, borrowDate, dueDate, status, fineAmount);
    }
}
