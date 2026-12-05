package model;

import java.util.Locale;

/** Produk minuman dengan pilihan ukuran Regular atau Large. */
public class Minuman extends Produk {

    public static final String VARIAN_REGULAR = "Regular";
    public static final String VARIAN_LARGE = "Large";

    // Nilai tambahan ini merupakan asumsi awal proyek dan dapat disepakati ulang tim.
    public static final double TAMBAHAN_LARGE = 5000.0;

    public Minuman(String id, String nama, double hargaDasar,
                   String kategori, int stok) {
        super(id, nama, hargaDasar, kategori, stok);
    }

    /** Harga satuan minuman berdasarkan ukuran yang dipilih. */
    @Override
    public double hitungHargaAkhir(String varian) {
        if (varian == null || varian.isBlank()) {
            throw new IllegalArgumentException("Ukuran minuman harus dipilih.");
        }

        String ukuran = varian.trim().toLowerCase(Locale.ROOT);
        switch (ukuran) {
            case "regular":
            case "reguler":
                return getHargaDasar();
            case "large":
                return getHargaDasar() + TAMBAHAN_LARGE;
            default:
                throw new IllegalArgumentException(
                        "Ukuran minuman tidak valid. Pilih Regular atau Large."
                );
        }
    }
}
