package repository;

import model.User;
import util.FileHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository implements Repository<User> {

    private static final String FILE_PATH = "data/users.csv";
    private static final String HEADER = "username,password,namaLengkap";

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try {
            List<String> barisList = FileHelper.bacaFile(FILE_PATH);
            for (int i = 1; i < barisList.size(); i++) {
                String[] k = barisList.get(i).split(",");
                if (k.length < 3) continue;
                users.add(new User(k[0].trim(), k[1].trim(), k[2].trim()));
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca users.csv: " + e.getMessage());
        }
        return users;
    }

    public User login(String username, String password) {
        for (User u : findAll()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    @Override
    public void save(User item) {
        String baris = String.format("%s,%s,%s",
                item.getUsername(), item.getPassword(), item.getNamaLengkap());
        try {
            FileHelper.tambahBaris(FILE_PATH, baris, HEADER);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan user: " + e.getMessage());
        }
    }

    @Override
    public void delete(String username) {
        List<User> semua = findAll();
        semua.removeIf(u -> u.getUsername().equals(username));
        List<String> barisList = new ArrayList<>();
        barisList.add(HEADER);
        for (User u : semua) {
            barisList.add(String.format("%s,%s,%s",
                    u.getUsername(), u.getPassword(), u.getNamaLengkap()));
        }
        try {
            FileHelper.tulisFile(FILE_PATH, barisList);
        } catch (IOException e) {
            System.err.println("Gagal menghapus user: " + e.getMessage());
        }
    }
}