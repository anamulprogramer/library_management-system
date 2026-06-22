package com.library;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Member;
import com.library.service.LibraryManager;

public class Main {
    public static void main(String[] args) {
        LibraryManager library = new LibraryManager();

        System.out.println("========== Library Management System ==========");

        // Add books
        library.addBook("978-0-06-112008-4", "To Kill a Mockingbird", "Harper Lee", "Fiction", 3, 1960);
        library.addBook("978-0-7432-7356-5", "1984", "George Orwell", "Dystopian", 2, 1949);
        library.addBook("978-0-14-028329-7", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction", 4, 1925);
        library.addBook("978-0-7432-7357-2", "Clean Code", "Robert C. Martin", "Technology", 2, 2008);

        System.out.println("\n--- Books Added ---");
        library.listAllBooks().forEach(System.out::println);

        // Register members
        library.registerMember("M001", "Rahim Uddin", "rahim@example.com", "01711000001",
                Member.MembershipType.STANDARD);
        library.registerMember("M002", "Sumaiya Akter", "sumaiya@example.com", "01711000002",
                Member.MembershipType.PREMIUM);
        library.registerMember("M003", "Karim Hossain", "karim@example.com", "01711000003",
                Member.MembershipType.BASIC);

        System.out.println("\n--- Members Registered ---");
        library.listAllMembers().forEach(System.out::println);

        // Borrow books
        System.out.println("\n--- Borrowing Books ---");
        BorrowRecord r1 = library.borrowBook("M001", "978-0-06-112008-4");
        System.out.println("Borrowed: " + r1);

        BorrowRecord r2 = library.borrowBook("M002", "978-0-7432-7356-5");
        System.out.println("Borrowed: " + r2);

        BorrowRecord r3 = library.borrowBook("M001", "978-0-14-028329-7");
        System.out.println("Borrowed: " + r3);

        // Check available books
        System.out.println("\n--- Available Books After Borrowing ---");
        library.listAvailableBooks().forEach(b -> System.out.printf("  %s (%d available)%n",
                b.getTitle(), b.getAvailableCopies()));

        // Return a book
        System.out.println("\n--- Returning a Book ---");
        BorrowRecord returned = library.returnBook("M001", "978-0-06-112008-4");
        System.out.println("Returned: " + returned);
        System.out.printf("Fine for this return: %.2f BDT%n", returned.getFineAmount());

        // Stats
        System.out.println();
        library.printLibraryStats();
    }
}
