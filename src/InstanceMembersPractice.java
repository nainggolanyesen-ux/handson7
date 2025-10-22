import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InstanceMembersPractice {
    public static void main(String[] args) {
        /*
         * PRAKTIK HANDS-ON: Instance Variables & Methods
         */

        // ===== INSTANCE VARIABLES BASICS =====
        System.out.println("=== INSTANCE VARIABLES BASICS ===");

        // Buat 3 object BankAccount dengan data berbeda
        BankAccount acc1 = new BankAccount("001", "Yesen Nainggolan", "Tabungan", 500000);
        BankAccount acc2 = new BankAccount("002", "Andi", "Giro", 300000);
        BankAccount acc3 = new BankAccount("003", "Sari", "Tabungan", 700000);

        // Tampilkan saldo masing-masing account
        acc1.displayBalance();
        acc2.displayBalance();
        acc3.displayBalance();

        // Lakukan transaksi pada masing-masing account
        acc1.deposit(100000);
        acc2.withdraw(50000);
        acc3.deposit(250000);

        // Tunjukkan bahwa perubahan pada satu object tidak mempengaruhi yang lain
        System.out.println("\nSetelah transaksi:");
        acc1.displayBalance();
        acc2.displayBalance();
        acc3.displayBalance();

        // ===== INSTANCE METHODS ADVANCED =====
        System.out.println("\n=== INSTANCE METHODS ADVANCED ===");

        acc1.calculateInterest(5);
        acc1.displayBalance();
        System.out.println("Status akun: " + acc1.getAccountStatus());
        acc1.deactivateAccount();
        System.out.println("Status akun setelah dinonaktifkan: " + acc1.getAccountStatus());

        // ===== METHOD INTERACTION =====
        System.out.println("\n=== METHOD INTERACTION ===");
        acc2.deposit(100000).calculateInterest(2.5).displayBalance();

        // ===== OBJECT COLLABORATION =====
        System.out.println("\n=== OBJECT COLLABORATION ===");

        acc3.transfer(acc1, 150000);

        // Print history transaksi
        acc1.printStatement();
        acc3.printStatement();
    }
}

// ===== CLASS DEFINITIONS =====

class BankAccount {
    // Instance variables
    private String accountNumber;
    private String accountHolderName;
    private String accountType;
    private double balance;
    private boolean isActive;
    private ArrayList<Transaction> history = new ArrayList<>();

    // Constructors
    public BankAccount(String accountNumber, String name, String type, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = name;
        this.accountType = type;
        this.balance = balance;
        this.isActive = true;
    }

    public BankAccount(String accountNumber, String name) {
        this(accountNumber, name, "Tabungan", 0);
    }

    // ===== Instance Methods =====

    // Deposit
    public BankAccount deposit(double amount) {
        if (isActive && amount > 0) {
            balance += amount;
            history.add(new Transaction("DEPOSIT", amount, "Setoran ke akun"));
            System.out.println(accountHolderName + " menabung Rp" + amount);
        } else {
            System.out.println("Deposit gagal! Akun tidak aktif atau jumlah tidak valid.");
        }
        return this;
    }

    // Withdraw
    public boolean withdraw(double amount) {
        if (!isActive) {
            System.out.println("Akun tidak aktif, tidak bisa melakukan penarikan.");
            return false;
        }
        if (canWithdraw(amount)) {
            balance -= amount;
            history.add(new Transaction("WITHDRAW", amount, "Penarikan tunai"));
            System.out.println(accountHolderName + " menarik uang Rp" + amount);
            return true;
        } else {
            System.out.println("Saldo tidak mencukupi untuk penarikan.");
            return false;
        }
    }

    // Transfer
    public void transfer(BankAccount target, double amount) {
        if (this.withdraw(amount)) {
            target.deposit(amount);
            history.add(new Transaction("TRANSFER", amount, "Transfer ke " + target.accountHolderName));
            System.out.println("Transfer berhasil dari " + accountHolderName + " ke " + target.accountHolderName);
        }
    }

    // Hitung bunga
    public BankAccount calculateInterest(double rate) {
        if (isActive) {
            double interest = balance * (rate / 100);
            balance += interest;
            history.add(new Transaction("INTEREST", interest, "Bunga sebesar " + rate + "%"));
            System.out.println("Bunga Rp" + interest + " ditambahkan ke saldo.");
        }
        return this;
    }

    // Mengecek apakah bisa withdraw
    public boolean canWithdraw(double amount) {
        return amount > 0 && balance >= amount;
    }

    // Mengaktifkan / menonaktifkan akun
    public void activateAccount() {
        isActive = true;
    }

    public void deactivateAccount() {
        isActive = false;
    }

    // Get status akun
    public String getAccountStatus() {
        return isActive ? "AKTIF" : "NONAKTIF";
    }

    // Tampilkan saldo
    public void displayBalance() {
        System.out.println("Akun " + accountHolderName + " | Saldo: Rp" + balance);
    }

    // Print seluruh transaksi
    public void printStatement() {
        System.out.println("\n=== Riwayat Transaksi: " + accountHolderName + " ===");
        for (Transaction t : history) {
            t.printTransaction();
        }
    }
}

// ===== CLASS TRANSACTION =====
class Transaction {
    private static int nextId = 1;
    private int transactionId;
    private String type;
    private double amount;
    private String timestamp;
    private String description;

    public Transaction(String type, double amount, String description) {
        this.transactionId = nextId++;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public void printTransaction() {
        System.out.println("[" + transactionId + "] " + timestamp + " | " + type + " | Rp" + amount + " | " + description);
    }
}

// ===== CLASS CUSTOMER =====
class Customer {
    private String customerId;
    private String name;
    private String phone;
    private String email;
    private ArrayList<BankAccount> accounts = new ArrayList<>();

    public Customer(String id, String name, String phone, String email) {
        this.customerId = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public void addAccount(BankAccount acc) {
        accounts.add(acc);
    }

    public void showAccounts() {
        System.out.println("\nAkun milik " + name + ":");
        for (BankAccount acc : accounts) {
            acc.displayBalance();
        }
    }
}
