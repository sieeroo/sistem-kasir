package discount;

/**
 * Interface untuk seluruh jenis diskon.
 *
 * Setiap implementasi diskon harus menyediakan
 * perhitungan potongan berdasarkan subtotal.
 */
public interface Diskon {

    /**
     * Menghitung nominal potongan harga.
     *
     * @param subtotal total harga sebelum PB1 dan diskon
     * @return nominal potongan harga
     */
    double hitungDiskon(double subtotal);
}
