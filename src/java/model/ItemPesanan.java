
package model;

/**
 * Merepresentasikan satu baris item dalam keranjang pesanan.
 *
 * Setiap item memiliki produk, varian, jumlah, catatan,
 * harga satuan, dan subtotal.
 */
public class ItemPesanan {

    private final Produk produk;
    private final String varian;
    private final int jumlah;
    private final String catatan;
    private final double hargaSatuan;
    private final double subtotal;

    /**
     * Constructor utama ItemPesanan.
     *
     * @param produk produk yang dipilih
     * @param varian ukuran atau porsi produk
     * @param jumlah jumlah produk yang dipesan
     * @param catatan catatan khusus pelanggan
     */
    public ItemPesanan(
            Produk produk,
            String varian,
            int jumlah,
            String catatan) {

        if (produk == null) {
            throw new IllegalArgumentException(
                "Produk tidak boleh kosong."
            );
        }

        if (varian == null || varian.isBlank()) {
            throw new IllegalArgumentException(
                "Varian produk harus dipilih."
            );
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                "Jumlah pesanan harus lebih dari 0."
            );
        }

        this.produk = produk;
        this.varian = varian.trim();
        this.jumlah = jumlah;

        // Validasi catatan khusus untuk makanan.
        if (produk instanceof Makanan) {
            this.catatan =
                ((Makanan) produk).validasiCatatanKhusus(catatan);
        } else {
            this.catatan = validasiCatatan(catatan);
        }

        // Polymorphism: harga dihitung sesuai jenis produk.
        this.hargaSatuan =
            produk.hitungHargaAkhir(this.varian);

        // Menghitung subtotal satu baris keranjang.
        this.subtotal = pembulatan(
            this.hargaSatuan * this.jumlah
        );
    }

    /**
     * Constructor alternatif tanpa catatan khusus.
     */
    public ItemPesanan(
            Produk produk,
            String varian,
            int jumlah) {

        this(produk, varian, jumlah, "");
    }

    public Produk getProduk() {
        return produk;
    }

    public String getVarian() {
        return varian;
    }

    public int getJumlah() {
        return jumlah;
    }

    /**
     * Alias untuk mendukung penggunaan istilah qty.
     */
    public int getQty() {
        return jumlah;
    }

    public String getCatatan() {
        return catatan;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public double getSubtotal() {
        return subtotal;
    }

    /**
     * Validasi catatan umum.
     */
    private String validasiCatatan(String catatan) {

        if (catatan == null) {
            return "";
        }

        String hasil = catatan.trim()
                .replace('\n', ' ')
                .replace('\r', ' ');

        if (hasil.length() > 150) {
            throw new IllegalArgumentException(
                "Catatan maksimal 150 karakter."
            );
        }

        return hasil;
    }

    /**
     * Membulatkan nominal sampai dua angka desimal.
     */
    private static double pembulatan(double nilai) {
        return Math.round(nilai * 100.0) / 100.0;
    }

    @Override
    public String toString() {

        return String.format(
            "%s (%s) x%d = Rp%.0f",
            produk.getNama(),
            varian,
            jumlah,
            subtotal
        );
    }
}
