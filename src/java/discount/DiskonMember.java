package discount;

public class DiskonMember implements Diskon {
    public static final double PERSENTASE_DISKON = 0.10;
    @Override
    public double hitungDiskon(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                "Subtotal harus berupa angka valid " + "dan tidak boleh negatif."
            );
        }
        double potongan = subtotal * PERSENTASE_DISKON;

        return Math.round(potongan * 100.0) / 100.0;
    }
}