package util;

import model.ItemPesanan;
import model.Pesanan;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class StrukPrinter {

    private static final String FOLDER_STRUK = "struk";

    public File cetakStruk(Pesanan pesanan) {
        String namaFile = FOLDER_STRUK + File.separator + "STRUK-" + pesanan.getId() + ".txt";
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        sb.append("========================================\n");
        sb.append("      ♥ BIRU123 CAFFE & EATERY ♥        \n");
        sb.append("  Jl. Lovely Naturals No. 2, Surakarta  \n");
        sb.append("========================================\n");
        sb.append(String.format("ID Transaksi : %s\n", pesanan.getId()));
        sb.append(String.format("Kasir        : %s\n", pesanan.getNamaKasir()));
        sb.append(String.format("Waktu        : %s\n", pesanan.getWaktu().format(fmt)));
        sb.append("----------------------------------------\n");
        sb.append("   Item                        Harga\n");

        for (ItemPesanan item : pesanan.getDaftarItem()) {
            sb.append(String.format("%s (%s)\n",
                    item.getProduk().getNama(), item.getVarian()));
            sb.append(String.format("  %dx                          Rp %,.0f\n",
                    item.getJumlah(), item.getSubtotal()));
            if (item.getCatatan() != null && !item.getCatatan().isEmpty()) {
                sb.append(String.format("  Catatan: %s\n", item.getCatatan()));
            }
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal     : Rp %,.0f\n", pesanan.getSubtotal()));
        sb.append(String.format("PB1 (10%%)   : Rp %,.0f\n", pesanan.getPb1()));
        sb.append(String.format("Diskon       : Rp %,.0f\n", pesanan.getDiskon()));
        sb.append(String.format("Total        : Rp %,.0f\n", pesanan.getTotal()));
        sb.append(String.format("Metode Bayar : %s\n", pesanan.getMetodeBayar()));
        sb.append("----------------------------------------\n");
        sb.append("                                        \n");
        sb.append("Wi-Fi: biru123caffe\n");
        sb.append("Pass : pesandulukak\n");
        sb.append("                                        \n");
        sb.append("========================================\n");
        sb.append("      Terima Kasih atas Kunjungan       \n");
        sb.append("            www.biru123.com             \n");
        sb.append("             @biru123caffe              \n");
        sb.append("========================================\n");

        try {
            FileHelper.tulisTeks(namaFile, sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Gagal mencetak struk: " + e.getMessage(), e);
        }
        return new File(namaFile);
    }
}