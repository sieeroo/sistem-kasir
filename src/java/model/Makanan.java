package model;

import java.util.Locale;

public class Makanan extends Produk {
    public static final String VARIAN_REGULER = "Reguler";
    public static final String VARIAN_JUMBO = "Jumbo";
    public static final double TAMBAHAN_JUMBO = 8000.0;
    public static final int BATAS_CATATAN_KHUSUS = 150;

    public Makanan(String id, String nama, double hargaDasar, String kategori, int stok) {
        super(id, nama, hargaDasar, kategori, stok);
    }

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