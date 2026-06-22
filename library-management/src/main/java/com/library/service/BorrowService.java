package com.library.service;

import com.library.exception.LibraryException;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.MemberRepository;

import java.util.List;
import java.util.Optional;

public class BorrowService {
    private final BorrowRecordRepository recordRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public BorrowService(BorrowRecordRepository recordRepository,
                         BookRepository bookRepository,
                         MemberRepository memberRepository) {
        this.recordRepository = recordRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    public BorrowRecord borrowBook(String memberId, String isbn) {
        Member member = memberRepository.findById(memberId);

        if (!member.isActive()) {
            throw new LibraryException("Member account is inactive: " + memberId);
        }

        Book book = bookRepository.findByIsbn(isbn);

        if (!book.isAvailable()) {
            throw new LibraryException("No copies of '" + book.getTitle() + "' are currently available");
        }

        // Check if already borrowed
        Optional<BorrowRecord> existing = recordRepository.findActiveBorrowByMemberAndBook(memberId, isbn);
        if (existing.isPresent()) {
            throw new LibraryException("Member already has this book borrowed: " + isbn);
        }

        // Check borrowing limit
        int currentBorrows = recordRepository.countActiveBorrowsByMember(memberId);
        if (currentBorrows >= member.getMaxBooksAllowed()) {
            throw new LibraryException("Member has reached borrowing limit of " + member.getMaxBooksAllowed() + " books");
        }

        // Perform checkout
        book.checkout();
        bookRepository.updateBook(book);

        BorrowRecord record = new BorrowRecord(memberId, isbn);
        recordRepository.save(record);

        return record;
    }

    public BorrowRecord returnBook(String memberId, String isbn) {
        BorrowRecord record = recordRepository
                .findActiveBorrowByMemberAndBook(memberId, isbn)
                .orElseThrow(() -> new LibraryException(
                        "No active borrow record found for member " + memberId + " and book " + isbn));

        // Update book availability
        Book book = bookRepository.findByIsbn(isbn);
        book.returnBook();
        bookRepository.updateBook(book);

        // Mark record as returned
        record.markAsReturned();
        recordRepository.save(record);

        return record;
    }

    public List<BorrowRecord> getMemberBorrowHistory(String memberId) {
        memberRepository.findById(memberId); // validates member exists
        return recordRepository.findByMemberId(memberId);
    }

    public List<BorrowRecord> getMemberActiveRecords(String memberId) {
        return recordRepository.findActiveBorrowsByMember(memberId);
    }

    public List<BorrowRecord> getAllActiveBorrows() {
        return recordRepository.findActiveBorrows();
    }

    public List<BorrowRecord> getOverdueRecords() {
        List<BorrowRecord> overdue = recordRepository.findOverdueRecords();
        overdue.forEach(BorrowRecord::updateStatus);
        return overdue;
    }

    public double calculateMemberFines(String memberId) {
        return recordRepository.findByMemberId(memberId).stream()
                .mapToDouble(BorrowRecord::calculateFine)
                .sum();
    }

    public List<BorrowRecord> getBookBorrowHistory(String isbn) {
        bookRepository.findByIsbn(isbn); // validates book exists
        return recordRepository.findByBookIsbn(isbn);
    }

    public int getActiveBorrowCountForMember(String memberId) {
        return recordRepository.countActiveBorrowsByMember(memberId);
    }
}
