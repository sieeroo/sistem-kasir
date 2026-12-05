
package payment;

import exception.UangKurangException;

/**
 * Interface untuk seluruh metode pembayaran.
 *
 * Setiap metode pembayaran harus memiliki kemampuan
 * memproses pembayaran dan menyediakan nama metode.
 */
public interface Pembayaran {

    /**
     * Memproses pembayaran pelanggan.
     *
     * @param total total tagihan pelanggan
     * @param uang uang yang dibayarkan
     * @return true jika pembayaran berhasil
     * @throws UangKurangException jika uang tidak mencukupi
     */
    boolean bayar(double total, double uang)
            throws UangKurangException;

    /**
     * Mengembalikan nama metode pembayaran.
     */
    String getNama();

    /**
     * Alias untuk memperoleh nama metode pembayaran.
     */
    default String getNamaMetode() {
        return getNama();
    }
}
