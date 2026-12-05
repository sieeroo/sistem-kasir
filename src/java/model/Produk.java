package model;

/**
 * Kelas induk abstrak untuk seluruh menu kafe.
 *
 * Harga yang dikembalikan oleh hitungHargaAkhir(String) adalah harga satuan
 * setelah varian diterapkan. Perkalian dengan jumlah pesanan dilakukan oleh
 * ItemPesanan, bukan oleh kelas Produk.
 */
public abstract class Produk {

    private final String id;
    private String nama;
    private double hargaDasar;
    private String kategori;
    private int stok;

    public Produk(String id, String nama, double hargaDasar,
                  String kategori, int stok) {
        this.id = validasiTeks(id, "ID produk");
        this.nama = validasiTeks(nama, "Nama produk");
        this.hargaDasar = validasiHarga(hargaDasar);
        this.kategori = validasiTeks(kategori, "Kategori produk");
        this.stok = validasiStok(stok);
    }

    /**
     * Menghitung harga satuan setelah varian produk diterapkan.
     * Implementasi berbeda untuk Minuman dan Makanan (polymorphism).
     *
     * @param varian varian yang dipilih pelanggan
     * @return harga satuan akhir
     */
    public abstract double hitungHargaAkhir(String varian);

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = validasiTeks(nama, "Nama produk");
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(double hargaDasar) {
        this.hargaDasar = validasiHarga(hargaDasar);
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = validasiTeks(kategori, "Kategori produk");
    }

    public synchronized int getStok() {
        return stok;
    }

    public synchronized void setStok(int stok) {
        this.stok = validasiStok(stok);
    }

    /**
     * Mengurangi stok secara atomik.
     *
     * @param jumlah jumlah produk yang akan dikurangi
     * @return true jika stok berhasil dikurangi; false jika stok tidak cukup
     */
    public synchronized boolean kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }

        if (jumlah > stok) {
            return false;
        }

        stok -= jumlah;
        assert stok >= 0 : "Stok produk tidak boleh negatif";
        return true;
    }

    /** Menambah stok, misalnya setelah pengelolaan menu atau restock. */
    public synchronized void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        stok += jumlah;
    }

    private static String validasiTeks(String nilai, String namaField) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }

        String hasil = nilai.trim();
        // menu.csv menggunakan koma sebagai pemisah kolom.
        if (hasil.contains(",") || hasil.contains("\n") || hasil.contains("\r")) {
            throw new IllegalArgumentException(
                    namaField + " tidak boleh mengandung koma atau karakter baris baru."
            );
        }
        return hasil;
    }

    private static double validasiHarga(double harga) {
        if (!Double.isFinite(harga) || harga < 0) {
            throw new IllegalArgumentException("Harga dasar harus berupa angka valid dan tidak boleh negatif.");
        }
        return harga;
    }

    private static int validasiStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        return stok;
    }

    @Override
    public String toString() {
        return String.format(
                "%s - %s (%s) | Rp%.0f | Stok: %d",
                id, nama, kategori, hargaDasar, getStok()
        );
    }
}
