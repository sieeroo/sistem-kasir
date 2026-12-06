package discount;

public class TanpaDiskon implements Diskon {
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