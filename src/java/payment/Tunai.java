package payment;

import exception.UangKurangException;

import java.util.Locale;

public class Tunai implements Pembayaran {
    private double kembalian;

    public Tunai() {
        this.kembalian = 0.0;
    }

    @Override
    public boolean bayar(double total, double uang) throws UangKurangException {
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

        this.kembalian = Math.round(
            (uang - total) * 100.0
        ) / 100.0;

        return true;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public String getNama() {
        return "Tunai";
    }
}