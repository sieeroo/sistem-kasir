package model;

public class User {
    private final String username;
    private final String password;
    private final String namaLengkap;

    public User(String username, String password, String namaLengkap) {
        this.username = validasiTeks(username, "Username");
        this.password = validasiTeks(password, "Password");
        this.namaLengkap = validasiTeks(namaLengkap, "Nama lengkap");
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

    private static String validasiTeks(String nilai, String namaField) {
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