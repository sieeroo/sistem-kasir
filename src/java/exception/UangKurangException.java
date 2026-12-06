package exception;

public class UangKurangException extends Exception {
    public UangKurangException(String pesan) {
        super(pesan);
    }

    public UangKurangException(double totalTagihan, double uangDibayar) {
        super(
            String.format(
                java.util.Locale.forLanguageTag("id-ID"),
                "Uang pembayaran kurang. " +
                "Total tagihan: Rp%,.0f, " +
                "uang dibayarkan: Rp%,.0f.",
                totalTagihan,
                uangDibayar
            )
        );
    }
}