
package payment;

import exception.UangKurangException;

import java.util.Locale;

/**
 * Implementasi pembayaran secara tunai.
 *
 * Memvalidasi kecukupan uang dan menghitung kembalian.
 */
public class Tunai implements Pembayaran {

    private double kembalian;

    /**
     * Constructor Tunai.
     */
    public Tunai() {
        this.kembalian = 0.0;
    }

    /**
     * Memproses pembayaran tunai.
     *
     * @param total total tagihan
     * @param uang uang yang diberikan pelanggan
     * @return true jika pembayaran berhasil
     * @throws UangKurangException jika uang kurang
     */
    @Override
    public boolean bayar(double total, double uang)
            throws UangKurangException {

        // Reset kembalian sebelum memproses transaksi baru.
        this.kembalian = 0.0;

        if (!Double.isFinite(total) || total < 0) {
            throw new IllegalArgumentException(
                "Total pembayaran tidak valid."
            );
        }

        if (!Double.isFinite(uang) || uang < 0) {
            throw new IllegalArgumentException(
                "Nominal uang pembayaran tidak valid."
            );
        }

        if (uang < total) {

            throw new UangKurangException(
                String.format(
                    Locale.US,
                    "Uang pembayaran kurang. " +
                    "Total tagihan: Rp%.2f, " +
                    "uang dibayarkan: Rp%.2f.",
                    total,
                    uang
                )
            );
        }

        // Menghitung kembalian setelah pembayaran berhasil.
        this.kembalian = Math.round(
            (uang - total) * 100.0
        ) / 100.0;

        return true;
    }

    /**
     * Mengambil nominal kembalian.
     */
    public double getKembalian() {
        return kembalian;
    }

    /**
     * Nama metode pembayaran.
     */
    @Override
    public String getNama() {
        return "Tunai";
    }
}