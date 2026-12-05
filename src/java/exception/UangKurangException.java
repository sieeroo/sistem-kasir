
package exception;

/**
 * Custom exception ketika uang pembayaran
 * tidak mencukupi total tagihan pelanggan.
 */
public class UangKurangException extends Exception {

    /**
     * Constructor dengan pesan kesalahan langsung.
     */
    public UangKurangException(String pesan) {
        super(pesan);
    }

    /**
     * Constructor berdasarkan total tagihan
     * dan uang yang dibayarkan.
     */
    public UangKurangException(
            double totalTagihan,
            double uangDibayar) {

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
