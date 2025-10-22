import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * LibraryManagementSystem.java
 * Demonstrasi sistem manajemen perpustakaan sederhana dengan OOP lengkap.
 *
 * Nama file harus sesuai: LibraryManagementSystem.java
 */
public class LibraryManagementSystem {
    public static void main(String[] args) {
        System.out.println("=== LIBRARY MANAGEMENT SYSTEM ===");

        // Setup library
        Library myLibrary = new Library("Perpustakaan Nusantara", 5, 14);

        // Tambah buku
        myLibrary.addBook(new Book("9780140449136", "The Odyssey", "Homer", "Penguin", 1999, BookCategory.HISTORY, 3));
        myLibrary.addBook(new Book("9780307476463", "The Road", "Cormac McCarthy", "Vintage", 2006, BookCategory.FICTION, 2));
        myLibrary.addBook(new Book("9780262033848", "Introduction to Algorithms", "Cormen", "MIT Press", 2009, BookCategory.SCIENCE, 1));

        // Daftarkan member
        Member m1 = myLibrary.registerMember("M001", "Budi", "budi@mail.com", "0812345678", "Jl. Merdeka", MembershipType.STUDENT);
        Member m2 = myLibrary.registerMember("M002", "Ani", "ani@mail.com", "0898765432", "Jl. Sudirman", MembershipType.FACULTY);

        System.out.println("\n=== BOOK OPERATIONS ===");
        myLibrary.displayLibraryStats();

        System.out.println("\n=== BORROWING ===");
        // Budi pinjam The Odyssey
        boolean borrowOk1 = myLibrary.borrowBook("M001", "9780140449136");
        System.out.println("Pinjam berhasil (Budi -> The Odyssey): " + borrowOk1);

        // Budi pinjam Introduction to Algorithms
        boolean borrowOk2 = myLibrary.borrowBook("M001", "9780262033848");
        System.out.println("Pinjam berhasil (Budi -> Algorithms): " + borrowOk2);

        // Ani pinjam The Road
        boolean borrowOk3 = myLibrary.borrowBook("M002", "9780307476463");
        System.out.println("Pinjam berhasil (Ani -> The Road): " + borrowOk3);

        // Simulasi pengembalian lewat tanggal (kita buat record manual untuk demo overdue)
        System.out.println("\n=== SIMULATE RETURN / FINE ===");
        // Cari record untuk Budi - Odyssey
        Optional<BorrowRecord> recOpt = myLibrary.findBorrowRecord("M001", "9780140449136");
        if (recOpt.isPresent()) {
            BorrowRecord rec = recOpt.get();
            // make it overdue by setting return date later than dueDate (simulate by directly calling returnBook with a late date)
            LocalDate fakeReturnDate = rec.getDueDate().plusDays(5);
            double fine = rec.calculateFineOnDate(fakeReturnDate, Library.FINE_PER_DAY);
            System.out.println("Fine jika dikembalikan pada " + fakeReturnDate + " : " + fine);
            myLibrary.returnBook(rec.getRecordId(), fakeReturnDate);
        }

        System.out.println("\n=== REPORTS ===");
        myLibrary.generatePopularBooksReport();
        myLibrary.generateActiveMembersReport();
        myLibrary.generateOverdueReport();

        System.out.println("\n=== ADMIN FUNCTIONS ===");
        myLibrary.backup();
        myLibrary.maintenance();
    }
}

/* ========== Book ========== */
class Book {
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private int yearPublished;
    private BookCategory category;
    private int totalCopies;
    private int availableCopies;
    private int borrowCount;

    // Static counter
    private static int totalBooks = 0;

    public Book(String isbn, String title, String author, String publisher, int yearPublished, BookCategory category, int copies) {
        if (!LibraryUtils.isValidISBN(isbn)) throw new IllegalArgumentException("ISBN tidak valid: " + isbn);
        this.isbn = isbn;
        this.title = title == null ? "Untitled" : title;
        this.author = author == null ? "Unknown" : author;
        this.publisher = publisher == null ? "Unknown" : publisher;
        this.yearPublished = Math.max(0, yearPublished);
        this.category = category == null ? BookCategory.NON_FICTION : category;
        this.totalCopies = Math.max(0, copies);
        this.availableCopies = this.totalCopies;
        this.borrowCount = 0;
        totalBooks++;
    }

    // Getters & Setters (selective)
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYearPublished() { return yearPublished; }
    public BookCategory getCategory() { return category; }
    public int getAvailableCopies() { return availableCopies; }
    public int getTotalCopies() { return totalCopies; }
    public int getBorrowCount() { return borrowCount; }

    public static int getTotalBooks() { return totalBooks; }

    // Business methods
    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public boolean borrowBook() {
        if (isAvailable()) {
            availableCopies--;
            borrowCount++;
            return true;
        }
        return false;
    }

    public boolean returnBook() {
        if (availableCopies < totalCopies) {
            availableCopies++;
            return true;
        }
        return false;
    }

    public int getAgeInYears() {
        return LocalDate.now().getYear() - yearPublished;
    }

    public boolean isClassic() {
        return getAgeInYears() >= 50;
    }

    public void displayBookInfo() {
        System.out.println(title + " [" + isbn + "] by " + author + " | " + category + " | Available: " + availableCopies + "/" + totalCopies + " | Borrowed: " + borrowCount);
    }
}

/* ========== Member ========== */
class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate joinDate;
    private MembershipType membershipType;
    private boolean isActive;
    private List<String> borrowedIsbns; // list of borrowed ISBNs

    // Static counters
    private static int totalMembers = 0;
    public static final int MAX_BOOKS_ALLOWED_BASE = 3;

    public Member(String memberId, String name, String email, String phone, String address, MembershipType type) {
        if (memberId == null || memberId.trim().isEmpty()) throw new IllegalArgumentException("memberId required");
        if (!LibraryUtils.isValidEmail(email)) throw new IllegalArgumentException("Email tidak valid: " + email);
        this.memberId = memberId;
        this.name = name == null ? "NoName" : name;
        this.email = email;
        this.phone = phone == null ? "" : phone;
        this.address = address == null ? "" : address;
        this.joinDate = LocalDate.now();
        this.membershipType = type == null ? MembershipType.PUBLIC : type;
        this.isActive = true;
        this.borrowedIsbns = new ArrayList<>();
        totalMembers++;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public boolean isActive() { return isActive; }
    public MembershipType getMembershipType() { return membershipType; }
    public LocalDate getJoinDate() { return joinDate; }

    public static int getTotalMembers() { return totalMembers; }

    public int maxBooksAllowed() {
        switch (membershipType) {
            case STUDENT: return MAX_BOOKS_ALLOWED_BASE + 2;
            case FACULTY: return MAX_BOOKS_ALLOWED_BASE + 4;
            default: return MAX_BOOKS_ALLOWED_BASE;
        }
    }

    public boolean canBorrowMore() {
        return borrowedIsbns.size() < maxBooksAllowed();
    }

    public void borrowIsbn(String isbn) {
        borrowedIsbns.add(isbn);
    }

    public void returnIsbn(String isbn) {
        borrowedIsbns.remove(isbn);
    }

    public int borrowedCount() {
        return borrowedIsbns.size();
    }

    public void displayMemberInfo() {
        System.out.println("[" + memberId + "] " + name + " | Type: " + membershipType + " | Borrowed: " + borrowedCount());
    }

    public long calculateMembershipDurationDays() {
        return ChronoUnit.DAYS.between(joinDate, LocalDate.now());
    }
}

/* ========== BorrowRecord ========== */
class BorrowRecord {
    private String recordId;
    private String memberId;
    private String isbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;

    private static int totalRecords = 0;

    public BorrowRecord(String memberId, String isbn, int loanPeriodDays) {
        this.recordId = UUID.randomUUID().toString();
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(Math.max(1, loanPeriodDays));
        this.returnDate = null;
        this.fine = 0.0;
        totalRecords++;
    }

    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getIsbn() { return isbn; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }

    // Calculate fine if returned on given date
    public double calculateFineOnDate(LocalDate returnOnDate, double finePerDay) {
        if (returnOnDate == null) return 0.0;
        if (!returnOnDate.isAfter(dueDate)) return 0.0;
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnOnDate);
        return daysLate * finePerDay;
    }

    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    public void returnBook(LocalDate returnOnDate, double finePerDay) {
        this.returnDate = returnOnDate == null ? LocalDate.now() : returnOnDate;
        this.fine = calculateFineOnDate(this.returnDate, finePerDay);
    }

    public void extendLoan(int extraDays) {
        if (extraDays > 0) {
            this.dueDate = this.dueDate.plusDays(extraDays);
        }
    }
}

/* ========== Library ========== */
class Library {
    private List<Book> books;
    private List<Member> members;
    private List<BorrowRecord> borrowRecords;

    public static String libraryName;
    public static final double FINE_PER_DAY = 2.0; // currency units per day

    private int maxBooksPerMember;
    private int loanPeriodDays;

    public Library(String name, int maxBooksPerMember, int loanPeriodDays) {
        Library.libraryName = (name == null || name.isEmpty()) ? "Library" : name;
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
        this.borrowRecords = new ArrayList<>();
        this.maxBooksPerMember = Math.max(1, maxBooksPerMember);
        this.loanPeriodDays = Math.max(1, loanPeriodDays);
    }

    /* ===== Book management ===== */
    public void addBook(Book book) {
        if (book == null) return;
        books.add(book);
    }

    public boolean removeBookByIsbn(String isbn) {
        return books.removeIf(b -> b.getIsbn().equals(isbn));
    }

    public List<Book> searchBooksByTitle(String titlePart) {
        List<Book> res = new ArrayList<>();
        if (titlePart == null) return res;
        String lower = titlePart.toLowerCase();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(lower)) res.add(b);
        }
        return res;
    }

    public List<Book> getAvailableBooks() {
        List<Book> res = new ArrayList<>();
        for (Book b : books) if (b.isAvailable()) res.add(b);
        return res;
    }

    /* ===== Member management ===== */
    public Member registerMember(String memberId, String name, String email, String phone, String address, MembershipType type) {
        Member m = new Member(memberId, name, email, phone, address, type);
        members.add(m);
        return m;
    }

    public Optional<Member> getMemberById(String memberId) {
        return members.stream().filter(m -> m.getMemberId().equals(memberId)).findFirst();
    }

    public List<Member> getActiveMembers() {
        List<Member> res = new ArrayList<>();
        for (Member m : members) if (m.isActive()) res.add(m);
        return res;
    }

    /* ===== Borrowing ===== */
    public boolean borrowBook(String memberId, String isbn) {
        Optional<Member> mOpt = getMemberById(memberId);
        if (!mOpt.isPresent()) {
            System.out.println("Member tidak ditemukan: " + memberId);
            return false;
        }
        Member m = mOpt.get();
        Optional<Book> bOpt = books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst();
        if (!bOpt.isPresent()) {
            System.out.println("Buku tidak ditemukan: " + isbn);
            return false;
        }
        Book b = bOpt.get();

        if (!b.isAvailable()) {
            System.out.println("Buku tidak tersedia: " + b.getTitle());
            return false;
        }
        if (!m.canBorrowMore()) {
            System.out.println("Member telah mencapai batas peminjaman: " + m.getName());
            return false;
        }

        boolean borrowed = b.borrowBook();
        if (borrowed) {
            BorrowRecord rec = new BorrowRecord(memberId, isbn, this.loanPeriodDays);
            borrowRecords.add(rec);
            m.borrowIsbn(isbn);
            System.out.println("Pinjam sukses: " + m.getName() + " -> " + b.getTitle() + " | Due: " + rec.getDueDate());
            return true;
        }
        return false;
    }

    public boolean returnBook(String recordId) {
        return returnBook(recordId, LocalDate.now());
    }

    public boolean returnBook(String recordId, LocalDate returnDate) {
        Optional<BorrowRecord> rOpt = borrowRecords.stream().filter(r -> r.getRecordId().equals(recordId)).findFirst();
        if (!rOpt.isPresent()) {
            System.out.println("Record tidak ditemukan: " + recordId);
            return false;
        }
        BorrowRecord rec = rOpt.get();
        Optional<Book> bOpt = books.stream().filter(b -> b.getIsbn().equals(rec.getIsbn())).findFirst();
        Optional<Member> mOpt = getMemberById(rec.getMemberId());
        if (!bOpt.isPresent() || !mOpt.isPresent()) {
            System.out.println("Data buku/member tidak lengkap untuk pengembalian.");
            return false;
        }
        Book b = bOpt.get();
        Member m = mOpt.get();

        rec.returnBook(returnDate, FINE_PER_DAY);
        b.returnBook();
        m.returnIsbn(b.getIsbn());

        if (rec.getFine() > 0) {
            System.out.println("Buku dikembalikan dengan denda: " + rec.getFine());
        } else {
            System.out.println("Buku dikembalikan tepat waktu. Terima kasih.");
        }
        return true;
    }

    public Optional<BorrowRecord> findBorrowRecord(String memberId, String isbn) {
        return borrowRecords.stream()
                .filter(r -> r.getMemberId().equals(memberId) && r.getIsbn().equals(isbn) && r.getReturnDate() == null)
                .findFirst();
    }

    /* ===== Reporting ===== */
    public void generatePopularBooksReport() {
        System.out.println(">> Laporan Buku Terpopuler:");
        books.stream()
                .sorted(Comparator.comparingInt(Book::getBorrowCount).reversed())
                .limit(5)
                .forEach(Book::displayBookInfo);
    }

    public void generateActiveMembersReport() {
        System.out.println(">> Laporan Member Aktif (berdasarkan jumlah pinjaman saat ini):");
        members.stream()
                .sorted(Comparator.comparingInt(Member::borrowedCount).reversed())
                .limit(5)
                .forEach(Member::displayMemberInfo);
    }

    public void generateOverdueReport() {
        System.out.println(">> Laporan Overdue:");
        borrowRecords.stream()
                .filter(BorrowRecord::isOverdue)
                .forEach(r -> System.out.println("Record: " + r.getRecordId() + " | Member: " + r.getMemberId() + " | ISBN: " + r.getIsbn() + " | Due: " + r.getDueDate()));
    }

    /* ===== Utility / Admin ===== */
    public void displayLibraryStats() {
        System.out.println("Library: " + libraryName);
        System.out.println("Total Books: " + Book.getTotalBooks() + " | Available Books: " + getAvailableBooks().size());
        System.out.println("Total Members: " + Member.getTotalMembers() + " | Active Members: " + getActiveMembers().size());
    }

    public void backup() {
        System.out.println("[ADMIN] Backup data perpustakaan dibuat pada " + LocalDate.now());
    }

    public void maintenance() {
        System.out.println("[ADMIN] Maintenance: memeriksa konsistensi data...");
    }
}

/* ========== LibraryUtils (static utility) ========== */
class LibraryUtils {
    public static final int ISBN_MIN_LENGTH = 10;

    private LibraryUtils() { /* prevent instantiation */ }

    public static boolean isValidISBN(String isbn) {
        if (isbn == null) return false;
        String cleaned = isbn.replaceAll("[^0-9Xx]", "");
        return cleaned.length() >= ISBN_MIN_LENGTH;
    }

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.contains("@") && email.contains(".");
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    public static double calculateLateFee(long daysLate, double perDay) {
        if (daysLate <= 0) return 0.0;
        return daysLate * perDay;
    }
}

/* ========== Enums ========== */
enum BookCategory {
    FICTION,
    NON_FICTION,
    SCIENCE,
    HISTORY,
    BIOGRAPHY,
    TECHNOLOGY,
    CHILDREN
}

enum MembershipType {
    STUDENT,
    FACULTY,
    PUBLIC
}
