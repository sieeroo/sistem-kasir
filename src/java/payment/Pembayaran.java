package payment;

import exception.UangKurangException;

public interface Pembayaran {
    boolean bayar(double total, double uang) throws UangKurangException;

    String getNama();

    default String getNamaMetode() {
        return getNama();
    }
}