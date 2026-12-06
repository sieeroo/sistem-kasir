package payment;

import exception.UangKurangException;

public class Qris implements Pembayaran {
    private static final double KEMBALIAN = 0.0;

    @Override
    public boolean bayar(double total, double uang) throws UangKurangException {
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

    public double getKembalian() {
        return KEMBALIAN;
    }

    @Override
    public String getNama() {
        return "QRIS";
    }
}