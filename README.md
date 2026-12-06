# Sistem Kasir Modern Cafe & Eatery
Proyek ini merupakan aplikasi kasir sederhana untuk Cafe & Eatery yang
dibuat sebagai tugas mata kuliah Pemrograman Berorientasi Objek (PBO).
Aplikasi dikembangkan menggunakan Java dan JavaFX. Tujuannya adalah
membantu proses pemesanan dan pembayaran di kafe, sekaligus mengelola
antrean pesanan agar prosesnya lebih teratur.

## Gambaran Singkat
Pada aplikasi ini, kasir dapat memilih menu yang dipesan pelanggan,
memasukkannya ke keranjang, memilih diskon dan metode pembayaran, lalu
memproses transaksi. Setelah pembayaran berhasil, stok menu akan
diperbarui dan pesanan masuk ke antrean barista.

Sistem juga dirancang untuk menampilkan perubahan status pesanan, mulai
dari **MENUNGGU**, **DIPROSES**, sampai **SELESAI**.

## Fitur Utama
Beberapa fitur yang dirancang dalam aplikasi ini antara lain:
-   **Login kasir**, menggunakan data akun yang disimpan di
    `data/users.csv`.
-   **Katalog menu**, untuk melihat dan memilih makanan atau minuman.
-   **Kustomisasi pesanan**, seperti memilih ukuran minuman Regular atau
    Large, serta porsi makanan Reguler atau Jumbo dan menambahkan
    catatan.
-   **Keranjang belanja**, untuk melihat daftar pesanan dan jumlah yang
    dipilih.
-   **Perhitungan transaksi**, meliputi subtotal, PB1 sebesar 10%,
    diskon, dan total pembayaran.
-   **Pilihan pembayaran**, yaitu tunai dan QRIS (simulasi).
-   **Pembaruan stok**, setelah transaksi berhasil diproses.
-   **Cetak struk**, dalam bentuk file `.txt`.
-   **Antrean barista**, yang memproses pesanan menggunakan dua thread
    di latar belakang.
-   **Riwayat transaksi dan pengelolaan menu**, sebagai bagian dari
    rancangan aplikasi.

## Teknologi yang Digunakan
-   **Java 21** sebagai bahasa pemrograman.
-   **JavaFX** untuk membuat tampilan aplikasi.
-   **Maven** untuk mengatur proses build dan dependensi.
-   **JUnit 5** untuk pengujian otomatis.
-   **CSV dan TXT** untuk menyimpan data menu, akun, transaksi, dan
    struk.
-   **Multithreading** untuk menjalankan proses antrean barista.
-   **Git dan GitHub** untuk kolaborasi pengerjaan proyek.

## Struktur Folder
Struktur folder utama proyek:
``` text
sistem-kasir/
├── data/
│   ├── menu.csv
│   ├── users.csv
│   └── transaksi.csv
├── src/
│   ├── java/
│   │   ├── discount/
│   │   ├── exception/
│   │   ├── gui/
│   │   ├── model/
│   │   ├── payment/
│   │   ├── repository/
│   │   ├── service/
│   │   └── util/
│   └── test/
│       └── java/
│           └── test/
│               └── KasirServiceTest.java
├── struk/
├── pom.xml
└── README.md
```

Keterangan singkat:
-   `data/` menyimpan file data yang digunakan aplikasi.
-   `src/java/` berisi source code utama, yang dibagi ke beberapa
    package sesuai fungsinya.
-   `src/test/java/` berisi file pengujian.
-   `struk/` digunakan sebagai tempat penyimpanan struk transaksi.
-   `pom.xml` berisi konfigurasi Maven dan dependensi proyek.

File `data/transaksi.csv` dapat dibuat ketika transaksi pertama
disimpan. Isi folder `target/` merupakan hasil proses build Maven, bukan
source code utama.

## Persiapan Sebelum Menjalankan
Pastikan perangkat sudah memiliki:
1.  **JDK 21** atau versi Java yang sesuai dengan konfigurasi proyek.
2.  **Apache Maven**.
3.  **IDE** yang mendukung Java, misalnya Visual Studio Code dengan
    Extension Pack for Java.

Setelah repository di-clone, buka folder utama `sistem-kasir` di IDE.
Pastikan file `pom.xml` berada di folder utama proyek agar Maven dapat
membaca konfigurasi dan dependensinya.

## Menjalankan Pengujian
Buka terminal pada folder utama proyek, kemudian jalankan:
``` bash
mvn clean test
```
Perintah tersebut akan membersihkan hasil build sebelumnya, mengompilasi
source code, dan menjalankan pengujian otomatis menggunakan JUnit 5.

Jika proses berhasil, Maven akan menampilkan:
``` text
BUILD SUCCESS
```

Untuk menjalankan aplikasi dengan tampilan JavaFX, buka proyek melalui
IDE dan jalankan kelas utama `MainApp` setelah seluruh bagian aplikasi
terintegrasi. Pengujian melalui `mvn clean test` tidak sama dengan
menjalankan aplikasi JavaFX; pengujian tersebut digunakan untuk
memeriksa kode dan skenario tes.

## Alur Penggunaan Aplikasi
Secara umum, alur penggunaan aplikasi adalah sebagai berikut:
1.  Kasir masuk menggunakan akun yang tersedia di `data/users.csv`.
2.  Kasir memilih makanan atau minuman dari katalog.
3.  Kasir menentukan varian dan jumlah pesanan, serta menambahkan
    catatan jika diperlukan.
4.  Pesanan yang dipilih masuk ke keranjang.
5.  Sistem menghitung subtotal, PB1, diskon, dan total pembayaran.
6.  Kasir memilih metode pembayaran dan memasukkan jumlah uang jika
    menggunakan pembayaran tunai.
7.  Setelah pembayaran berhasil, stok menu diperbarui, transaksi
    disimpan, dan struk dibuat.
8.  Pesanan masuk ke antrean dan diproses oleh barista. Status pesanan
    berubah dari MENUNGGU, DIPROSES, hingga SELESAI.

## Pembagian Pengerjaan Tim
Pengerjaan proyek dibagi menjadi tiga bagian agar setiap anggota dapat
mengerjakan bagian yang berbeda.
  -----------------------------------------------------------------------
  Anggota                 Tanggung Jawab          Bagian Utama
  ----------------------- ----------------------- -----------------------
  Anggota 1               Core OOP dan logika     `model`, `payment`,
                          transaksi               `discount`,
                                                  `exception`, dan
                                                  `KasirService`

  Anggota 2               Antarmuka dan tampilan  `MainApp`, package
                          aplikasi                `gui`, dan `style.css`

  Anggota 3               Penyimpanan data dan    `repository`, `util`,
                          antrean pesanan         `AntrianService`,
                                                  `Barista`, dan file CSV
  -----------------------------------------------------------------------
Perubahan pada file yang menjadi tanggung jawab anggota lain sebaiknya
dibicarakan terlebih dahulu agar tidak menimbulkan konflik saat
penggabungan kode.

## Kolaborasi dengan Git
Proyek ini menggunakan Git dan GitHub untuk menyimpan serta
menggabungkan pekerjaan setiap anggota. Pengembangan dilakukan melalui
branch masing-masing, kemudian perubahan diajukan melalui Pull Request
untuk diperiksa sebelum digabungkan ke branch utama.

Contoh perintah untuk mengambil repository:
``` bash
git clone https://github.com/sieeroo/sistem-kasir.git
cd sistem-kasir
```

Sebelum mulai mengerjakan fitur, ambil pembaruan terbaru dari branch
utama:
``` bash
git checkout main
git pull
```

Setelah itu, pindah ke branch pekerjaan masing-masing. Simpan perubahan
dengan pesan commit yang menjelaskan apa yang dikerjakan, lalu push
branch ke GitHub dan ajukan Pull Request.

------------------------------------------------------------------------

Proyek ini dibuat untuk memenuhi tugas mata kuliah Pemrograman
Berorientasi Objek (PBO) dan dikembangkan secara berkelompok.