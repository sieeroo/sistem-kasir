package exception;

public class StokHabisException extends Exception {
    public StokHabisException(String pesan) {
        super(pesan);
    }

    public StokHabisException(String namaProduk, int stokTersedia) {
        super(
            "Stok " + namaProduk +
            " tidak cukup. Sisa stok: " + stokTersedia
        );
    }

    public StokHabisException(String namaProduk, int stokTersedia, int jumlahDiminta) {
        super(
            "Stok " + namaProduk + " tidak mencukupi. " +
            "Stok tersedia: " + stokTersedia +
            ", jumlah diminta: " + jumlahDiminta + "."
        );
    }
}