package repository;

import model.Pesanan;
import model.StatusPesanan;
import util.FileHelper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository implements Repository<Pesanan> {

    private static final String FILE_PATH = "data/transaksi.csv";
    private static final String HEADER = "id,namaKasir,waktu,subtotal,pb1,diskon,total,metodeBayar,status";

    @Override
    public List<Pesanan> findAll() {
        List<Pesanan> riwayat = new ArrayList<>();
        try {
            List<String> barisList = FileHelper.bacaBaris(FILE_PATH);
            for (int i = 1; i < barisList.size(); i++) { // skip header
                String[] k = barisList.get(i).split(",");
                if (k.length < 9) continue;

                Pesanan p = new Pesanan(
                        k[0].trim(),
                        k[1].trim(),
                        LocalDateTime.parse(k[2].trim()),
                        new ArrayList<>(),
                        Double.parseDouble(k[3].trim()),
                        Double.parseDouble(k[4].trim()),
                        Double.parseDouble(k[5].trim()),
                        Double.parseDouble(k[6].trim()),
                        k[7].trim(),
                        StatusPesanan.valueOf(k[8].trim())
                );
                riwayat.add(p);
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca transaksi.csv: " + e.getMessage());
        }
        return riwayat;
    }

    @Override
    public void save(Pesanan item) {
        String baris = String.format("%s,%s,%s,%.0f,%.0f,%.0f,%.0f,%s,%s",
                item.getId(),
                item.getNamaKasir(),
                item.getWaktu().toString(),
                item.getSubtotal(),
                item.getPb1(),
                item.getDiskon(),
                item.getTotal(),
                item.getMetodeBayar(),
                item.getStatus().name());
        try {
            FileHelper.tambahBaris(FILE_PATH, baris, HEADER);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan transaksi.csv: " + e.getMessage());
        }
    }

    @Override
    public void delete(String id) {
        List<Pesanan> semua = findAll();
        semua.removeIf(p -> p.getId().equals(id));
        List<String> barisList = new ArrayList<>();
        barisList.add(HEADER);
        for (Pesanan item : semua) {
            barisList.add(String.format("%s,%s,%s,%.0f,%.0f,%.0f,%.0f,%s,%s",
                    item.getId(), item.getNamaKasir(), item.getWaktu().toString(),
                    item.getSubtotal(), item.getPb1(), item.getDiskon(), item.getTotal(),
                    item.getMetodeBayar(), item.getStatus().name()));
        }
        try {
            FileHelper.tulisSemuaBaris(FILE_PATH, barisList);
        } catch (IOException e) {
            System.err.println("Gagal menghapus transaksi: " + e.getMessage());
        }
    }
}