import java.util.Scanner;

public class IntroToOOPPractice {
    public static void main(String[] args) {
        /*
         * PRAKTIK HANDS-ON: Introduction to OOP
         *
         * Tujuan:
         * - Memahami perbedaan antara pemrograman prosedural dan OOP
         * - Melihat manfaat class, object, dan enkapsulasi
         */

        // ===== SEBELUM OOP: CARA PROSEDURAL =====
        System.out.println("=== SEBELUM OOP: CARA PROSEDURAL ===");

        // Latihan 1: Data mahasiswa dengan variabel terpisah (cara lama)
        String namaMhs1 = "Andi";
        String nimMhs1 = "231001";
        String jurusanMhs1 = "Informatika";
        double ipkMhs1 = 3.5;

        String namaMhs2 = "Budi";
        String nimMhs2 = "231002";
        String jurusanMhs2 = "Sistem Informasi";
        double ipkMhs2 = 2.8;

        String namaMhs3 = "Citra";
        String nimMhs3 = "231003";
        String jurusanMhs3 = "Teknik Komputer";
        double ipkMhs3 = 3.9;

        // Print semua data mahasiswa (cara prosedural)
        System.out.println("Mahasiswa 1: " + namaMhs1 + " (" + nimMhs1 + ") - " + jurusanMhs1 + ", IPK: " + ipkMhs1);
        System.out.println("Mahasiswa 2: " + namaMhs2 + " (" + nimMhs2 + ") - " + jurusanMhs2 + ", IPK: " + ipkMhs2);
        System.out.println("Mahasiswa 3: " + namaMhs3 + " (" + nimMhs3 + ") - " + jurusanMhs3 + ", IPK: " + ipkMhs3);

        System.out.println("\n=== MASALAH DENGAN CARA PROSEDURAL ===");
        // 1. Sulit dikelola kalau data mahasiswa banyak
        // 2. Tidak efisien: banyak variabel untuk data sejenis
        // 3. Tidak ada keterkaitan antara data dan perilaku (method)

        // ===== DENGAN OOP: CARA OBJECT-ORIENTED =====
        System.out.println("\n=== DENGAN OOP: CARA OBJECT-ORIENTED ===");

        // Membuat object mahasiswa
        Mahasiswa m1 = new Mahasiswa("Andi", "231001", "Informatika", 3.5);
        Mahasiswa m2 = new Mahasiswa("Budi", "231002", "Sistem Informasi", 2.8);
        Mahasiswa m3 = new Mahasiswa("Citra", "231003", "Teknik Komputer", 3.9);

        // Menampilkan data mahasiswa menggunakan method
        m1.tampilkanInfo();
        m2.tampilkanInfo();
        m3.tampilkanInfo();

        // ===== ANALOGI DUNIA NYATA =====
        System.out.println("\n=== ANALOGI DUNIA NYATA ===");

        Buku b1 = new Buku("Pemrograman Java", "Eko Kurniawan", "ISBN123", 2020, true);
        Buku b2 = new Buku("Struktur Data", "Andi Wijaya", "ISBN456", 2021, true);

        Perpustakaan perpustakaan = new Perpustakaan();

        perpustakaan.pinjamBuku(m1, b1);
        perpustakaan.pinjamBuku(m2, b2);
        perpustakaan.kembalikanBuku(m1, b1);

        // ===== KEUNTUNGAN OOP =====
        System.out.println("\n=== KEUNTUNGAN OOP ===");
        // 1. Kode lebih terorganisir dan mudah dikelola
        // 2. Reusable (bisa digunakan ulang)
        // 3. Mudah dikembangkan tanpa mengubah struktur utama
        // 4. Data lebih aman dengan enkapsulasi
        // 5. Lebih mudah dimodelkan sesuai dunia nyata
    }
}

// ===== CLASS MAHASISWA =====
class Mahasiswa {
    // Instance variables
    private String nama;
    private String nim;
    private String jurusan;
    private double ipk;

    // Constructor
    public Mahasiswa(String nama, String nim, String jurusan, double ipk) {
        this.nama = nama;
        this.nim = nim;
        this.jurusan = jurusan;
        this.ipk = ipk;
    }

    // Methods
    public void tampilkanInfo() {
        System.out.println("Nama: " + nama + " | NIM: " + nim + " | Jurusan: " + jurusan + " | IPK: " + ipk);
        System.out.println("Status: " + (lulus() ? "Lulus" : "Tidak Lulus"));
        System.out.println("Predikat: " + predikat());
        System.out.println("------------------------------------");
    }

    public boolean lulus() {
        return ipk >= 2.75;
    }

    public String predikat() {
        if (ipk >= 3.75) return "Cumlaude";
        else if (ipk >= 3.0) return "Baik";
        else if (ipk >= 2.75) return "Cukup";
        else return "Kurang";
    }

    public String getNama() {
        return nama;
    }
}

// ===== CLASS BUKU =====
class Buku {
    private String judul;
    private String penulis;
    private String isbn;
    private int tahunTerbit;
    private boolean tersedia;

    // Constructor
    public Buku(String judul, String penulis, String isbn, int tahunTerbit, boolean tersedia) {
        this.judul = judul;
        this.penulis = penulis;
        this.isbn = isbn;
        this.tahunTerbit = tahunTerbit;
        this.tersedia = tersedia;
    }

    // Methods
    public void tampilkanInfo() {
        System.out.println(judul + " oleh " + penulis + " (" + tahunTerbit + ") - " + (tersedia ? "Tersedia" : "Dipinjam"));
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void pinjam() {
        if (tersedia) {
            tersedia = false;
            System.out.println("Buku \"" + judul + "\" berhasil dipinjam.");
        } else {
            System.out.println("Buku \"" + judul + "\" sedang tidak tersedia.");
        }
    }

    public void kembalikan() {
        if (!tersedia) {
            tersedia = true;
            System.out.println("Buku \"" + judul + "\" telah dikembalikan.");
        } else {
            System.out.println("Buku \"" + judul + "\" sudah tersedia di perpustakaan.");
        }
    }

    public String getJudul() {
        return judul;
    }
}

// ===== CLASS PERPUSTAKAAN =====
class Perpustakaan {
    public void pinjamBuku(Mahasiswa m, Buku b) {
        System.out.println(m.getNama() + " mencoba meminjam buku \"" + b.getJudul() + "\"...");
        b.pinjam();
    }

    public void kembalikanBuku(Mahasiswa m, Buku b) {
        System.out.println(m.getNama() + " mengembalikan buku \"" + b.getJudul() + "\"...");
        b.kembalikan();
    }
}
