package repository;

import model.Makanan;
import model.Minuman;
import model.Produk;
import util.FileHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProdukRepository implements Repository<Produk> {

    private static final String FILE_PATH = "data/menu.csv";
    private static final String HEADER = "id,nama,kategori,harga,stok,jenis";

    @Override
    public List<Produk> findAll() {
        List<Produk> daftarProduk = new ArrayList<>();
        try {
            List<String> barisList = FileHelper.bacaBaris(FILE_PATH);
            for (int i = 1; i < barisList.size(); i++) { // skip header
                String[] kolom = barisList.get(i).split(",");
                if (kolom.length < 6) continue;

                String id = kolom[0].trim();
                String nama = kolom[1].trim();
                String kategori = kolom[2].trim();
                double harga = Double.parseDouble(kolom[3].trim());
                int stok = Integer.parseInt(kolom[4].trim());
                String jenis = kolom[5].trim();

                if (jenis.equalsIgnoreCase("Minuman")) {
                    daftarProduk.add(new Minuman(id, nama, harga, kategori, stok));
                } else {
                    daftarProduk.add(new Makanan(id, nama, harga, kategori, stok));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Gagal membaca menu.csv: " + e.getMessage());
        }
        return daftarProduk;
    }

    @Override
    public void save(Produk item) {
        List<Produk> semua = findAll();
        boolean ditemukan = false;

        for (int i = 0; i < semua.size(); i++) {
            if (semua.get(i).getId().equals(item.getId())) {
                semua.set(i, item); // update jika ID sudah ada
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            semua.add(item); // tambah baru
        }
        simpanSemua(semua);
    }

    @Override
    public void delete(String id) {
        List<Produk> semua = findAll();
        semua.removeIf(p -> p.getId().equals(id));
        simpanSemua(semua);
    }

    public synchronized void simpanSemua(List<Produk> daftarProduk) {
        List<String> barisList = new ArrayList<>();
        barisList.add(HEADER);
        for (Produk p : daftarProduk) {
            String jenis = (p instanceof Minuman) ? "Minuman" : "Makanan";
            barisList.add(String.format("%s,%s,%s,%.0f,%d,%s",
                    p.getId(), p.getNama(), p.getKategori(), p.getHargaDasar(), p.getStok(), jenis));
        }
        try {
            FileHelper.tulisSemuaBaris(FILE_PATH, barisList);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan menu.csv: " + e.getMessage());
        }
    }
}