package model;

public class ItemPesanan {
    private final Produk produk;
    private final String varian;
    private final int jumlah;
    private final String catatan;
    private final double hargaSatuan;
    private final double subtotal;

    public ItemPesanan(Produk produk, String varian, int jumlah, String catatan) {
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

        if (produk instanceof Makanan) {
            this.catatan =
                ((Makanan) produk).validasiCatatanKhusus(catatan);
        } else {
            this.catatan = validasiCatatan(catatan);
        }

        this.hargaSatuan =
            produk.hitungHargaAkhir(this.varian);

        this.subtotal = pembulatan(
            this.hargaSatuan * this.jumlah
        );
    }

    public ItemPesanan(Produk produk, String varian, int jumlah) {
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