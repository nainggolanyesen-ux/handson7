public class StaticVsInstancePractice {
    public static void main(String[] args) {
        /*
         * PRAKTIK HANDS-ON: Static vs Instance
         */

        // ===== STATIC VARIABLES DEMO =====
        System.out.println("=== STATIC VARIABLES DEMO ===");

        Counter c1 = new Counter("Counter-1");
        Counter c2 = new Counter("Counter-2");
        Counter c3 = new Counter("Counter-3");

        c1.displayCounterInfo();
        c2.displayCounterInfo();
        c3.displayCounterInfo();

        System.out.println("Total global count (static): " + Counter.getGlobalCount());

        // ===== STATIC METHODS DEMO =====
        System.out.println("\n=== STATIC METHODS DEMO ===");

        double area = MathUtils.calculateCircleArea(7);
        System.out.println("Luas lingkaran (r=7): " + area);

        double distance = MathUtils.calculateDistance(0, 0, 3, 4);
        System.out.println("Jarak titik (0,0) ke (3,4): " + distance);

        System.out.println("Apakah 17 bilangan prima? " + MathUtils.isPrime(17));
        System.out.println("Faktorial 5 = " + MathUtils.factorial(5));
        System.out.println("2 pangkat 8 = " + MathUtils.power(2, 8));

        // ===== STATIC VS INSTANCE COMPARISON =====
        System.out.println("\n=== STATIC VS INSTANCE COMPARISON ===");

        Student.setUniversityName("Universitas Nusantara");

        Student s1 = new Student("S001", "Budi", "Informatika", 3.9);
        Student s2 = new Student("S002", "Ani", "Sistem Informasi", 3.6);
        Student s3 = new Student("S003", "Rudi", "Teknik Elektro", 3.2);

        s1.displayStudentInfo();
        s2.displayStudentInfo();
        s3.displayStudentInfo();

        System.out.println("Total mahasiswa: " + Student.getTotalStudents());
        System.out.println("Nama universitas: " + Student.getUniversityName());

        // ===== STATIC INITIALIZATION =====
        System.out.println("\n=== STATIC INITIALIZATION ===");
        DatabaseConnection db1 = DatabaseConnection.getConnection();
        db1.executeQuery("SELECT * FROM users");
        DatabaseConnection db2 = DatabaseConnection.getConnection();
        System.out.println("Total koneksi aktif: " + DatabaseConnection.getActiveConnectionCount());
        DatabaseConnection.closeAllConnections();

        // ===== BEST PRACTICES =====
        System.out.println("\n=== BEST PRACTICES ===");
        Counter.displayAppInfo();
    }
}

// ===== CLASS DEFINITIONS =====

class Counter {
    // Static variables
    private static int globalCount = 0;
    static final String APP_NAME = "CounterApp v1.0";

    // Instance variables
    private int instanceCount;
    private String counterName;

    // Static initialization block
    static {
        System.out.println("[Static Block] Counter class loaded...");
    }

    // Constructor
    public Counter(String counterName) {
        this.counterName = counterName;
        globalCount++;
        instanceCount++;
    }

    // Static methods
    public static int getGlobalCount() {
        return globalCount;
    }

    public static void resetGlobalCount() {
        globalCount = 0;
    }

    public static void displayAppInfo() {
        System.out.println("Aplikasi: " + APP_NAME + " | Global count: " + globalCount);
    }

    // Instance methods
    public int getInstanceCount() {
        return instanceCount;
    }

    public void incrementInstance() {
        instanceCount++;
    }

    public void displayCounterInfo() {
        System.out.println(counterName + " => InstanceCount: " + instanceCount + ", GlobalCount: " + globalCount);
    }
}

// Utility class dengan static methods
class MathUtils {
    static final double PI = 3.14159;
    static final double E = 2.71828;

    private MathUtils() {
        // Private constructor mencegah instansiasi
    }

    public static double calculateCircleArea(double radius) {
        return PI * radius * radius;
    }

    public static double calculateDistance(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static boolean isPrime(int number) {
        if (number <= 1) return false;
        for (int i = 2; i <= Math.sqrt(number); i++) {
            if (number % i == 0) return false;
        }
        return true;
    }

    public static int factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    public static double power(double base, int exponent) {
        double result = 1;
        for (int i = 1; i <= exponent; i++) {
            result *= base;
        }
        return result;
    }
}

// Simulasi class dengan static connection pool
class DatabaseConnection {
    private static int maxConnections = 3;
    private static int activeConnections = 0;
    private static boolean isInitialized = false;

    private String connectionId;
    private boolean isConnected;
    private String database = "MainDB";

    // Static initialization block
    static {
        System.out.println("[Static Block] Inisialisasi connection pool...");
        isInitialized = true;
    }

    private DatabaseConnection(String id) {
        this.connectionId = id;
        this.isConnected = false;
    }

    public static DatabaseConnection getConnection() {
        if (!isInitialized) {
            System.out.println("❌ Connection pool belum diinisialisasi!");
            return null;
        }
        if (activeConnections < maxConnections) {
            activeConnections++;
            DatabaseConnection conn = new DatabaseConnection("CONN-" + activeConnections);
            conn.connect();
            return conn;
        } else {
            System.out.println("❌ Tidak dapat membuat koneksi baru, pool penuh!");
            return null;
        }
    }

    public static void closeAllConnections() {
        System.out.println("🔒 Semua koneksi ditutup.");
        activeConnections = 0;
    }

    public static int getActiveConnectionCount() {
        return activeConnections;
    }

    public void connect() {
        isConnected = true;
        System.out.println(connectionId + " terhubung ke " + database);
    }

    public void disconnect() {
        if (isConnected) {
            isConnected = false;
            activeConnections--;
            System.out.println(connectionId + " terputus.");
        }
    }

    public void executeQuery(String query) {
        if (isConnected) {
            System.out.println(connectionId + " menjalankan query: " + query);
        } else {
            System.out.println("❌ Tidak bisa menjalankan query, belum terhubung.");
        }
    }
}

// Class Student dengan static & instance members
class Student {
    private static String universityName;
    private static int totalStudents = 0;

    private String studentId;
    private String name;
    private String major;
    private double gpa;

    public Student(String studentId, String name, String major, double gpa) {
        this.studentId = studentId;
        this.name = name;
        this.major = major;
        this.gpa = gpa;
        totalStudents++;
    }

    // Static methods
    public static int getTotalStudents() {
        return totalStudents;
    }

    public static void setUniversityName(String name) {
        universityName = name;
    }

    public static String getUniversityName() {
        return universityName;
    }

    // Instance methods
    public void updateGPA(double newGPA) {
        this.gpa = newGPA;
    }

    public void displayStudentInfo() {
        System.out.println("[" + studentId + "] " + name + " - " + major +
                " | GPA: " + gpa + " | " + universityName);
    }

    public boolean isHonorStudent() {
        return gpa >= 3.7;
    }
}
