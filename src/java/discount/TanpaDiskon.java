
package discount;

/**
 * Implementasi diskon tanpa potongan harga.
 *
 * Digunakan ketika pelanggan tidak memiliki
 * diskon khusus atau status member.
 */
public class TanpaDiskon implements Diskon {

    /**
     * Menghasilkan nominal potongan sebesar nol.
     *
     * @param subtotal total harga sebelum diskon
     * @return 0.0 karena tidak ada potongan
     */
    @Override
    public double hitungDiskon(double subtotal) {

        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                "Subtotal harus berupa angka valid " +
                "dan tidak boleh negatif."
            );
        }

        return 0.0;
    }

}
