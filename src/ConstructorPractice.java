import java.time.LocalDate;
import java.time.Period;

public class ConstructorPractice {
    public static void main(String[] args) {
        /*
         * PRAKTIK HANDS-ON: Constructors
         */

        // ===== DEFAULT VS CUSTOM CONSTRUCTOR =====
        System.out.println("=== DEFAULT VS CUSTOM CONSTRUCTOR ===");

        // Default constructor → tidak didefinisikan secara eksplisit
        SimpleClass obj1 = new SimpleClass();
        obj1.message = "Ini menggunakan default constructor bawaan Java";
        System.out.println(obj1.message);

        // Custom constructor → dibuat manual
        Product p1 = new Product("P001", "Laptop", "Laptop Gaming 16GB RAM", 15000000, "Elektronik", 10, "ASUS");
        p1.displayProductInfo();

        // ===== CONSTRUCTOR OVERLOADING =====
        System.out.println("\n=== CONSTRUCTOR OVERLOADING ===");

        Product p2 = new Product("P002", "Mouse", 150000);
        Product p3 = new Product(p1); // copy constructor
        Product p4 = new Product();   // default values

        p2.displayProductInfo();
        p3.displayProductInfo();
        p4.displayProductInfo();

        // ===== KEYWORD THIS =====
        System.out.println("\n=== KEYWORD THIS ===");

        p2.applyDiscount(10);
        p2.displayProductInfo();

        // ===== CONSTRUCTOR CHAINING =====
        System.out.println("\n=== CONSTRUCTOR CHAINING ===");

        Employee e1 = new Employee();
        Employee e2 = new Employee("E002", "Yesen", "Nainggolan", "IT");
        Employee e3 = new Employee("E003", "Andi", "Simanjuntak", "Finance", "Manager", 8000000, LocalDate.of(2020, 1, 10));

        e1.getEmployeeInfo();
        e2.getEmployeeInfo();
        e3.getEmployeeInfo();

        e3.giveRaise(10);
        e3.getEmployeeInfo();

        // ===== INITIALIZATION ORDER =====
        System.out.println("\n=== INITIALIZATION ORDER ===");
        InitializationDemo demo = new InitializationDemo();
    }
}

// ===== CLASS DEFINITIONS =====

// Simple class tanpa custom constructor
class SimpleClass {
    String message;
}

// ===== PRODUCT CLASS =====
class Product {
    String productId;
    String name;
    String description;
    double price;
    String category;
    int inStock;
    String supplier;

    // Constructor 1: Full parameters
    public Product(String productId, String name, String description, double price, String category, int inStock, String supplier) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.inStock = inStock;
        this.supplier = supplier;
    }

    // Constructor 2: Essential only
    public Product(String productId, String name, double price) {
        this(productId, name, "Tidak ada deskripsi", price, "Umum", 0, "Tidak diketahui");
    }

    // Constructor 3: Copy constructor
    public Product(Product other) {
        this(other.productId, other.name, other.description, other.price, other.category, other.inStock, other.supplier);
    }

    // Constructor 4: Default
    public Product() {
        this("P000", "Produk Default", "Belum ditentukan", 0.0, "Tidak ada", 0, "Unknown");
    }

    // Methods
    public void displayProductInfo() {
        System.out.println("[" + productId + "] " + name + " - Rp" + price + " | Stock: " + inStock + " | Kategori: " + category);
    }

    public void updateStock(int quantity) {
        this.inStock += quantity;
    }

    public void applyDiscount(double percentage) {
        double discount = price * (percentage / 100);
        this.price -= discount;
        System.out.println("Diskon " + percentage + "% diterapkan ke " + name + ". Harga baru: Rp" + price);
    }

    public boolean isAvailable() {
        return inStock > 0;
    }
}

// ===== EMPLOYEE CLASS =====
class Employee {
    String employeeId;
    String firstName;
    String lastName;
    String department;
    String position;
    double salary;
    LocalDate hireDate;

    // Constructor chaining
    public Employee() {
        this("E001", "John", "Doe", "General", "Staff", 5000000, LocalDate.now());
        System.out.println("Employee default constructor dipanggil");
    }

    public Employee(String employeeId, String firstName, String lastName, String department) {
        this(employeeId, firstName, lastName, department, "Staff", 5000000, LocalDate.now());
        System.out.println("Employee partial constructor dipanggil");
    }

    public Employee(String employeeId, String firstName, String lastName, String department, String position, double salary, LocalDate hireDate) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
        this.position = position;
        this.salary = salary;
        this.hireDate = hireDate;
        System.out.println("Employee full constructor dipanggil untuk " + firstName);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int calculateYearsOfService() {
        return Period.between(hireDate, LocalDate.now()).getYears();
    }

    public void getEmployeeInfo() {
        System.out.println("\nEmployee: " + getFullName());
        System.out.println("Dept: " + department + " | Posisi: " + position + " | Gaji: Rp" + salary);
        System.out.println("Lama bekerja: " + calculateYearsOfService() + " tahun");
    }

    public void giveRaise(double percentage) {
        salary += salary * (percentage / 100);
        System.out.println("Kenaikan gaji " + percentage + "% diberikan kepada " + getFullName());
    }
}

// ===== INITIALIZATION DEMO =====
class InitializationDemo {
    // Instance variable initialization
    private String message = initMessage();
    private int number = initNumber();

    public InitializationDemo() {
        System.out.println("Constructor InitializationDemo dipanggil");
    }

    private String initMessage() {
        System.out.println("Inisialisasi variabel message");
        return "Hello Initialization!";
    }

    private int initNumber() {
        System.out.println("Inisialisasi variabel number");
        return 123;
    }
}
