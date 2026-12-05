
package exception;

/**
 * Custom exception ketika stok produk tidak mencukupi
 * jumlah yang dipesan pelanggan.
 */
public class StokHabisException extends Exception {

    /**
     * Constructor dengan pesan kesalahan langsung.
     */
    public StokHabisException(String pesan) {
        super(pesan);
    }

    /**
     * Constructor dengan informasi produk dan stok tersedia.
     */
    public StokHabisException(String namaProduk, int stokTersedia) {

        super(
            "Stok " + namaProduk +
            " tidak cukup. Sisa stok: " + stokTersedia
        );
    }

    /**
     * Constructor dengan informasi stok dan jumlah pesanan.
     */
    public StokHabisException(
            String namaProduk,
            int stokTersedia,
            int jumlahDiminta) {

        super(
            "Stok " + namaProduk + " tidak mencukupi. " +
            "Stok tersedia: " + stokTersedia +
            ", jumlah diminta: " + jumlahDiminta + "."
        );
    }
}
