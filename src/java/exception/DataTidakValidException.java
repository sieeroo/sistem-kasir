package exception;

public class DataTidakValidException extends RuntimeException {
    public DataTidakValidException(String pesan) {
        super(pesan);
    }

    public DataTidakValidException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}