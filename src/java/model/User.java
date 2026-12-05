
package model;

/**
 * Menyimpan informasi akun pengguna sistem kasir.
 *
 * Data pengguna terdiri dari username, password,
 * dan nama lengkap yang dibaca dari users.csv.
 */
public class User {

    private final String username;
    private final String password;
    private final String namaLengkap;

    /**
     * Constructor untuk membuat objek User.
     *
     * @param username   nama akun pengguna
     * @param password   kata sandi pengguna
     * @param namaLengkap nama lengkap pengguna
     */
    public User(
            String username,
            String password,
            String namaLengkap) {

        this.username = validasiTeks(username, "Username");
        this.password = validasiTeks(password, "Password");
        this.namaLengkap = validasiTeks(
                namaLengkap, "Nama lengkap"
        );
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    /**
     * Memastikan data teks tidak kosong atau null.
     */
    private static String validasiTeks(
            String nilai, String namaField) {

        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(
                    namaField + " tidak boleh kosong."
            );
        }

        return nilai.trim();
    }

    @Override
    public String toString() {
        return String.format(
                "User{username='%s', namaLengkap='%s'}",
                username,
                namaLengkap
        );
    }
}
