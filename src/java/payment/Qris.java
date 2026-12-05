
package payment;

import exception.UangKurangException;

/**
 * Implementasi pembayaran menggunakan QRIS.
 *
 * Pembayaran QRIS disimulasikan berhasil apabila
 * nominal yang dibayarkan sama dengan total tagihan.
 * Metode ini tidak menghasilkan kembalian.
 */
public class Qris implements Pembayaran {

    private static final double KEMBALIAN = 0.0;

    /**
     * Memproses pembayaran QRIS.
     *
     * @param total total tagihan pelanggan
     * @param uang nominal pembayaran QRIS
     * @return true jika pembayaran berhasil
     * @throws UangKurangException jika pembayaran kurang
     */
    @Override
    public boolean bayar(double total, double uang)
            throws UangKurangException {

        if (!Double.isFinite(total) || total < 0) {
            throw new IllegalArgumentException(
                "Total pembayaran tidak valid."
            );
        }

        if (!Double.isFinite(uang) || uang < 0) {
            throw new IllegalArgumentException(
                "Nominal pembayaran QRIS tidak valid."
            );
        }

        // Membandingkan nominal hingga dua angka desimal.
        long totalSen = Math.round(total * 100.0);
        long uangSen = Math.round(uang * 100.0);

        if (uangSen < totalSen) {
            throw new UangKurangException(
                "Pembayaran QRIS belum sesuai dengan " +
                "total tagihan. Silakan selesaikan pembayaran."
            );
        }

        if (uangSen > totalSen) {
            throw new IllegalArgumentException(
                "Pembayaran QRIS harus sesuai dengan " +
                "total tagihan dan tidak menghasilkan kembalian."
            );
        }

        return true;
    }

    /**
     * QRIS tidak menghasilkan kembalian.
     */
    public double getKembalian() {
        return KEMBALIAN;
    }

    /**
     * Nama metode pembayaran.
     */
    @Override
    public String getNama() {
        return "QRIS";
    }
}
