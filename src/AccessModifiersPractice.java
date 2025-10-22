public class AccessModifiersPractice {
    public static void main(String[] args) {
        /*
         * PRAKTIK HANDS-ON: Access Modifiers & Encapsulation
         *
         * Tujuan:
         * - Memahami perbedaan antara public variable vs private variable
         * - Menerapkan encapsulation dengan getter dan setter
         * - Mengenal berbagai access modifier
         */

        // ===== MASALAH DENGAN PUBLIC VARIABLES =====
        System.out.println("=== MASALAH DENGAN PUBLIC VARIABLES ===");

        // Contoh objek dengan public variables (BadExample)
        BadExample bad = new BadExample("Budi", 25, 5000, "budi@example.com");
        System.out.println("Sebelum korupsi data: " + bad);

        // Data bisa diubah secara sembarangan
        bad.name = "";
        bad.age = -10;
        bad.salary = -2000;
        bad.email = "bukanEmail";

        System.out.println("Setelah korupsi data: " + bad);

        // ===== ENCAPSULATION SOLUTION =====
        System.out.println("\n=== ENCAPSULATION SOLUTION ===");

        GoodExample good = new GoodExample("Ani", 30, 7000, "ani@example.com");
        System.out.println("Data awal: " + good);

        // Coba ubah dengan nilai invalid
        good.setName("");
        good.setAge(70);
        good.setSalary(-5000);
        good.setEmail("salahFormatEmail");

        System.out.println("Setelah percobaan ubah data invalid: " + good);

        good.setSalary(9000);
        System.out.println("Setelah ubah gaji valid: " + good);
        System.out.println("Apakah usia pensiun? " + good.isRetirementAge());
        System.out.println("Perkiraan pajak: " + good.calculateTax());

        // ===== ACCESS MODIFIER COMBINATIONS =====
        System.out.println("\n=== ACCESS MODIFIER COMBINATIONS ===");

        AccessModifierDemo demo = new AccessModifierDemo();
        demo.publicMethod();      // bisa diakses
        demo.defaultMethod();     // bisa diakses (karena 1 file)
        demo.protectedMethod();   // bisa diakses (karena 1 package)
        // demo.privateMethod();  // tidak bisa diakses dari luar class

        demo.testAccess();

        // ===== GETTER/SETTER BEST PRACTICES =====
        System.out.println("\n=== GETTER/SETTER BEST PRACTICES ===");

        BankAccountSecure acc = new BankAccountSecure("123456789", 10000, "1234");
        System.out.println("Nomor Akun: " + acc.getAccountNumber());
        acc.deposit(5000);
        acc.withdraw(2000, "1234");
        acc.checkBalance("1234");
        acc.changePin("1234", "5678");
        acc.checkBalance("5678");
    }
}

// ===== CLASS DEFINITIONS =====

// ❌ Contoh buruk: public variables tanpa kontrol
class BadExample {
    public String name;
    public int age;
    public double salary;
    public String email;

    public BadExample(String name, int age, double salary, String email) {
        this.name = name;
        this.age = age;
        this.salary = salary;
        this.email = email;
    }

    @Override
    public String toString() {
        return "BadExample{name='" + name + "', age=" + age +
                ", salary=" + salary + ", email='" + email + "'}";
    }
}

// ✅ Contoh baik: menggunakan encapsulation
class GoodExample {
    private String name;
    private int age;
    private double salary;
    private String email;

    public GoodExample(String name, int age, double salary, String email) {
        setName(name);
        setAge(age);
        setSalary(salary);
        setEmail(email);
    }

    // Getter
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getSalary() { return salary; }
    public String getEmail() { return email; }

    // Setter dengan validasi
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("❌ Nama tidak boleh kosong!");
        } else {
            this.name = name;
        }
    }

    public void setAge(int age) {
        if (age < 17 || age > 65) {
            System.out.println("❌ Umur harus antara 17 - 65 tahun!");
        } else {
            this.age = age;
        }
    }

    public void setSalary(double salary) {
        if (salary <= 0) {
            System.out.println("❌ Gaji harus positif!");
        } else {
            this.salary = salary;
        }
    }

    public void setEmail(String email) {
        if (!validateEmail(email)) {
            System.out.println("❌ Format email tidak valid!");
        } else {
            this.email = email;
        }
    }

    // Helper method validasi
    private boolean validateEmail(String email) {
        return email.contains("@") && email.contains(".");
    }

    public boolean isRetirementAge() {
        return age >= 60;
    }

    public double calculateTax() {
        return salary * 0.1;
    }

    @Override
    public String toString() {
        return "GoodExample{name='" + name + "', age=" + age +
                ", salary=" + salary + ", email='" + email + "'}";
    }
}

// ✅ Simulasi keamanan akun bank dengan encapsulation
class BankAccountSecure {
    private String accountNumber;
    private double balance;
    private String pin;
    private boolean isLocked = false;

    public BankAccountSecure(String accountNumber, double balance, String pin) {
        this.accountNumber = accountNumber;
        this.balance = Math.max(balance, 0);
        this.pin = (pin != null && pin.length() == 4) ? pin : "0000";
    }

    public void deposit(double amount) {
        if (isValidAmount(amount)) {
            balance += amount;
            System.out.println("✅ Deposit berhasil: " + amount);
        } else {
            System.out.println("❌ Jumlah deposit tidak valid.");
        }
    }

    public void withdraw(double amount, String pin) {
        if (validatePin(pin) && isValidAmount(amount)) {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("✅ Penarikan berhasil: " + amount);
            } else {
                System.out.println("❌ Saldo tidak cukup!");
            }
        } else {
            System.out.println("❌ Gagal menarik uang. PIN salah atau jumlah tidak valid.");
        }
    }

    public void checkBalance(String pin) {
        if (validatePin(pin)) {
            System.out.println("💰 Saldo saat ini: " + balance);
        } else {
            System.out.println("❌ PIN salah!");
        }
    }

    public void changePin(String oldPin, String newPin) {
        if (validatePin(oldPin) && newPin.length() == 4) {
            this.pin = newPin;
            System.out.println("✅ PIN berhasil diubah.");
        } else {
            System.out.println("❌ Gagal mengubah PIN.");
        }
    }

    private boolean validatePin(String pin) {
        if (this.pin.equals(pin)) return true;
        else {
            lockAccount();
            return false;
        }
    }

    private void lockAccount() {
        this.isLocked = true;
    }

    private boolean isValidAmount(double amount) {
        return amount > 0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountStatus() {
        return isLocked ? "🔒 Terkunci" : "✅ Aktif";
    }

    // Contoh write-only (tidak punya getter)
    public void setSecurityLevel(int level) {
        System.out.println("🔐 Tingkat keamanan diatur ke level " + level);
    }
}

// ✅ Demonstrasi berbagai access modifier
class AccessModifierDemo {
    private String privateField = "Private";
    protected String protectedField = "Protected";
    String defaultField = "Default";
    public String publicField = "Public";

    private void privateMethod() {
        System.out.println("Private method called");
    }

    protected void protectedMethod() {
        System.out.println("Protected method called");
    }

    void defaultMethod() {
        System.out.println("Default method called");
    }

    public void publicMethod() {
        System.out.println("Public method called");
    }

    public void testAccess() {
        System.out.println("\n[AccessModifierDemo Test]");
        System.out.println("Private Field: " + privateField);
        System.out.println("Protected Field: " + protectedField);
        System.out.println("Default Field: " + defaultField);
        System.out.println("Public Field: " + publicField);

        privateMethod();
        protectedMethod();
        defaultMethod();
        publicMethod();
    }
}
