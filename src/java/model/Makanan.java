package model;

import java.util.Locale;

/** Produk makanan dengan pilihan porsi Reguler atau Jumbo. */
public class Makanan extends Produk {

    public static final String VARIAN_REGULER = "Reguler";
    public static final String VARIAN_JUMBO = "Jumbo";

    // Nilai tambahan ini merupakan asumsi awal proyek dan dapat disepakati ulang tim.
    public static final double TAMBAHAN_JUMBO = 8000.0;
    public static final int BATAS_CATATAN_KHUSUS = 150;

    public Makanan(String id, String nama, double hargaDasar,
                   String kategori, int stok) {
        super(id, nama, hargaDasar, kategori, stok);
    }

    /** Harga satuan makanan berdasarkan porsi yang dipilih. */
    @Override
    public double hitungHargaAkhir(String varian) {
        if (varian == null || varian.isBlank()) {
            throw new IllegalArgumentException("Porsi makanan harus dipilih.");
        }

        String porsi = varian.trim().toLowerCase(Locale.ROOT);
        switch (porsi) {
            case "reguler":
            case "regular":
                return getHargaDasar();
            case "jumbo":
                return getHargaDasar() + TAMBAHAN_JUMBO;
            default:
                throw new IllegalArgumentException(
                        "Porsi makanan tidak valid. Pilih Reguler atau Jumbo."
                );
        }
    }

    /**
     * Memvalidasi catatan khusus makanan.
     * Catatan yang dipilih pelanggan nantinya disimpan pada ItemPesanan,
     * bukan pada objek Produk di katalog, agar catatan tiap transaksi tidak
     * saling menimpa.
     *
     * @param catatan catatan seperti "tanpa saus" atau "saus dipisah"
     * @return catatan yang sudah dirapikan; string kosong jika tidak ada catatan
     */
    public String validasiCatatanKhusus(String catatan) {
        if (catatan == null) {
            return "";
        }

        String hasil = catatan.trim().replace('\n', ' ').replace('\r', ' ');
        if (hasil.length() > BATAS_CATATAN_KHUSUS) {
            throw new IllegalArgumentException(
                    "Catatan khusus maksimal " + BATAS_CATATAN_KHUSUS + " karakter."
            );
        }
        return hasil;
    }
}
