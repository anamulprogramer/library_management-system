package com.library.service;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.MemberRepository;

import java.util.List;
import java.util.Optional;

/**
 * LibraryManager — top-level facade for the Library Management System.
 * All client code should interact through this class.
 */
public class LibraryManager {
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;

    public LibraryManager() {
        BookRepository bookRepo = new BookRepository();
        MemberRepository memberRepo = new MemberRepository();
        BorrowRecordRepository recordRepo = new BorrowRecordRepository();

        this.bookService = new BookService(bookRepo);
        this.memberService = new MemberService(memberRepo);
        this.borrowService = new BorrowService(recordRepo, bookRepo, memberRepo);
    }

    // Constructor for dependency injection (testing)
    public LibraryManager(BookService bookService, MemberService memberService, BorrowService borrowService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
    }

    // ── Book operations ──────────────────────────────────────────────────────
    public Book addBook(String isbn, String title, String author, String genre, int copies, int year) {
        return bookService.addBook(isbn, title, author, genre, copies, year);
    }

    public Book findBook(String isbn) {
        return bookService.getBookByIsbn(isbn);
    }

    public List<Book> searchBooks(String keyword) {
        List<Book> byTitle = bookService.searchByTitle(keyword);
        List<Book> byAuthor = bookService.searchByAuthor(keyword);
        byAuthor.stream().filter(b -> !byTitle.contains(b)).forEach(byTitle::add);
        return byTitle;
    }

    public List<Book> listAvailableBooks() {
        return bookService.getAvailableBooks();
    }

    public List<Book> listAllBooks() {
        return bookService.getAllBooks();
    }

    // ── Member operations ────────────────────────────────────────────────────
    public Member registerMember(String id, String name, String email, String phone,
                                  Member.MembershipType type) {
        return memberService.registerMember(id, name, email, phone, type);
    }

    public Member findMember(String memberId) {
        return memberService.getMemberById(memberId);
    }

    public List<Member> listAllMembers() {
        return memberService.getAllMembers();
    }

    // ── Borrow / Return ──────────────────────────────────────────────────────
    public BorrowRecord borrowBook(String memberId, String isbn) {
        return borrowService.borrowBook(memberId, isbn);
    }

    public BorrowRecord returnBook(String memberId, String isbn) {
        return borrowService.returnBook(memberId, isbn);
    }

    public List<BorrowRecord> getMemberBorrows(String memberId) {
        return borrowService.getMemberActiveRecords(memberId);
    }

    public List<BorrowRecord> getOverdueBooks() {
        return borrowService.getOverdueRecords();
    }

    public double getMemberFines(String memberId) {
        return borrowService.calculateMemberFines(memberId);
    }

    // ── Statistics ───────────────────────────────────────────────────────────
    public void printLibraryStats() {
        System.out.println("====== Library Statistics ======");
        System.out.println("Total Books    : " + bookService.getTotalBookCount());
        System.out.println("Total Members  : " + memberService.getTotalMemberCount());
        System.out.println("Active Borrows : " + borrowService.getAllActiveBorrows().size());
        System.out.println("Overdue Books  : " + borrowService.getOverdueRecords().size());
        System.out.println("================================");
    }
}
