# Biru123 Cafe & Eatery
Aplikasi kasir desktop berbasis Java dan JavaFX untuk membantu operasional pemesanan dan pembayaran di Cafe & Eatery. Aplikasi menangani pencatatan pesanan pelanggan ke keranjang, detail perhitungan seperti pajak, pembayaran tunai/QRIS, cetak struk ke file, dan pembaruan stok.


## Fitur Utama
* **Autentikasi Pengguna:** Login menggunakan data akun yang tersimpan pada `data/users.csv`.
* **Katalog & Kustomisasi Menu:** Pemilihan menu makanan/minuman beserta varian ukuran atau porsi (Reguler/Jumbo) serta catatan khusus.
* **Keranjang & Perhitungan Otomatis:** Menghitung subtotal, potongan diskon, pajak, dan total pembayaran.
* **Metode Pembayaran:** Mendukung pembayaran Tunai dan QRIS.
* **File I/O :** Menyimpan data menu, akun, dan riwayat transaksi dalam format `.csv`, serta mencetak bukti transaksi ke folder `struk/` dalam format `.txt`.
* **Multithreading:** Pesanan yang sudah dibayar otomatis masuk antrean dan dikerjakan secara paralel oleh dua *thread* barista di latar belakang dengan status `MENUNGGU`, `DIPROSES`, hingga `SELESAI`.
* **Manajemen Menu & Laporan:** Pengelolaan data menu dan rekap riwayat transaksi.


## Teknologi yang Digunakan

* **Java 21** & **JavaFX 21** (Antarmuka grafis desktop)
* **Apache Maven** (Manajemen dependensi dan *build*)
* **JUnit 5** (Unit testing)
* **CSV & TXT** (Penyimpanan data lokal dan bukti struk)
* **Java Concurrency / Multithreading** (`BlockingQueue` & `ExecutorService` untuk antrean barista)


## Struktur Folder

```text
sistem-kasir/
├── data/
│   ├── menu.csv          # Data katalog menu dan stok
│   ├── users.csv         # Data akun login kasir/admin
│   └── transaksi.csv     # Log riwayat transaksi
├── src/
│   ├── java/
│   │   ├── discount/     # Strategi perhitungan diskon
│   │   ├── exception/    # Custom exception (stok habis, uang kurang, dll)
│   │   ├── gui/          # Tampilan antarmuka JavaFX
│   │   ├── model/        # Entitas data (Produk, Makanan, Minuman, Pesanan/Transaksi, User)
│   │   ├── payment/      # Metode pembayaran (Tunai & QRIS)
│   │   ├── repository/   # Baca-tulis data CSV
│   │   ├── service/      # Logika transaksi dan thread antrean barista
│   │   ├── util/         # Helper File I/O dan pencetak struk
│   │   ├── MainApp.java  # Kelas utama JavaFX
│   │   └── Launcher.java # Entry point untuk menjalankan aplikasi
│   ├── resources/
│   │   └── style.css     # Styling tampilan JavaFX
│   └── test/             # Pengujian otomatis (JUnit 5)
├── struk/                # Folder output file struk (.txt)
├── pom.xml               # Konfigurasi Maven
└── README.md
```

---

## Cara Kloning Repository

Pastikan **Git**, **JDK 21**, dan **Apache Maven** sudah terinstal di perangkat. Jalankan perintah berikut di terminal untuk mengambil repository:

```bash
git clone https://github.com/sieeroo/sistem-kasir.git
```

## Cara Kompilasi, Pengujian, dan Menjalankan Aplikasi

Pastikan terminal berada di direktori utama `sistem-kasir`

**1. Kompilasi & Menjalankan Unit Test**
```bash
mvn clean test
```

**2. Menjalankan Aplikasi JavaFX**
```bash
mvn javafx:run
```


**3. Build ke Executable JAR**
```bash
mvn clean package
```
File `.jar` hasil build akan tersimpan di dalam folder `sistem-kasir/`.

## Anggota Kelompok 6

* **Rafi Muhammad Farhad** L0125062 - Core OOP, model entitas, dan logika transaksi
* **Ready Biru Prawira** L0125090 - Antarmuka JavaFX dan styling
* **Rangga Budi Satria** L0125143 - Penyimpanan File I/O dan multithreading