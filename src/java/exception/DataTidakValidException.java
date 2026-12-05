
package exception;

/**
 * Custom exception untuk input atau data
 * yang tidak memenuhi ketentuan sistem.
 *
 * Menggunakan RuntimeException agar signature
 * kontrak KasirService tidak perlu diubah.
 */
public class DataTidakValidException extends RuntimeException {

    /**
     * Constructor dengan pesan kesalahan.
     */
    public DataTidakValidException(String pesan) {
        super(pesan);
    }

    /**
     * Constructor dengan pesan dan penyebab kesalahan.
     */
    public DataTidakValidException(
            String pesan,
            Throwable penyebab) {

        super(pesan, penyebab);
    }
}
