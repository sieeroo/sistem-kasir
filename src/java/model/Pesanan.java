
package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menyimpan seluruh informasi transaksi pelanggan.
 *
 * Satu Pesanan dapat memiliki banyak ItemPesanan.
 */
public class Pesanan {

    private final String id;
    private final String namaKasir;
    private final LocalDateTime waktu;
    private final List<ItemPesanan> items;

    private final double subtotal;
    private final double pb1;
    private final double diskon;
    private final double total;

    private final String metodeBayar;
    private final double uangDibayar;
    private final double kembalian;

    // Diperbarui oleh thread Barista.
    private volatile StatusPesanan status;

    /**
     * Constructor utama dengan informasi pembayaran lengkap.
     */
    public Pesanan(
            String id,
            String namaKasir,
            LocalDateTime waktu,
            List<ItemPesanan> items,
            double subtotal,
            double pb1,
            double diskon,
            double total,
            String metodeBayar,
            double uangDibayar,
            double kembalian) {

        this.id = validasiTeks(id, "ID pesanan");
        this.namaKasir = validasiTeks(
            namaKasir, "Nama kasir"
        );

        if (waktu == null) {
            throw new IllegalArgumentException(
                "Waktu pesanan tidak boleh kosong."
            );
        }

        if (items == null) {
            throw new IllegalArgumentException(
                "Daftar item pesanan tidak boleh null."
            );
        }

        for (ItemPesanan item : items) {
            if (item == null) {
                throw new IllegalArgumentException(
                    "Item pesanan tidak boleh null."
                );
            }
        }

        this.waktu = waktu;

        // Salinan defensif agar daftar item tidak dapat
        // diubah secara langsung dari luar objek Pesanan.
        this.items = Collections.unmodifiableList(
            new ArrayList<>(items)
        );

        this.subtotal = validasiNominal(
            subtotal, "Subtotal"
        );

        this.pb1 = validasiNominal(pb1, "PB1");

        this.diskon = validasiNominal(
            diskon, "Diskon"
        );

        this.total = validasiNominal(total, "Total");

        this.metodeBayar = validasiTeks(
            metodeBayar, "Metode pembayaran"
        );

        this.uangDibayar = validasiNominal(
            uangDibayar, "Uang dibayar"
        );

        this.kembalian = validasiNominal(
            kembalian, "Kembalian"
        );

        // Status awal setiap transaksi.
        this.status = StatusPesanan.MENUNGGU;
    }

    /**
     * Constructor alternatif dengan waktu otomatis
     * dan pembayaran dianggap pas.
     */
    public Pesanan(
            String id,
            String namaKasir,
            List<ItemPesanan> items,
            double subtotal,
            double pb1,
            double diskon,
            double total,
            String metodeBayar) {

        this(
            id,
            namaKasir,
            LocalDateTime.now(),
            items,
            subtotal,
            pb1,
            diskon,
            total,
            metodeBayar,
            total,
            0.0
        );
    }

    /**
     * Constructor alternatif dengan waktu yang ditentukan.
     */
    public Pesanan(
            String id,
            String namaKasir,
            LocalDateTime waktu,
            List<ItemPesanan> items,
            double subtotal,
            double pb1,
            double diskon,
            double total,
            String metodeBayar) {

        this(
            id,
            namaKasir,
            waktu,
            items,
            subtotal,
            pb1,
            diskon,
            total,
            metodeBayar,
            total,
            0.0
        );
    }

    /**
     * Constructor khusus untuk memuat riwayat transaksi
     * dari TransaksiRepository.
     *
     * Status pesanan diperoleh dari data CSV.
     */
    public Pesanan(
            String id,
            String namaKasir,
            LocalDateTime waktu,
            List<ItemPesanan> items,
            double subtotal,
            double pb1,
            double diskon,
            double total,
            String metodeBayar,
            StatusPesanan status) {

        this(
            id,
            namaKasir,
            waktu,
            items,
            subtotal,
            pb1,
            diskon,
            total,
            metodeBayar,
            total,
            0.0
        );

        if (status == null) {
            throw new IllegalArgumentException(
                "Status pesanan tidak boleh kosong."
            );
        }

        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getNoPesanan() {
        return id;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public List<ItemPesanan> getItems() {
        return items;
    }

    public List<ItemPesanan> getDaftarItem() {
        return items;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getPb1() {
        return pb1;
    }

    public double getDiskon() {
        return diskon;
    }

    public double getTotal() {
        return total;
    }

    public double hitungTotal() {
        return total;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public double getUangDibayar() {
        return uangDibayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    public StatusPesanan getStatus() {
        return status;
    }

    /**
     * Mengubah status pesanan.
     * Dipanggil oleh Barista saat memproses antrian.
     */
    public void setStatus(StatusPesanan status) {

        if (status == null) {
            throw new IllegalArgumentException(
                "Status pesanan tidak boleh kosong."
            );
        }

        this.status = status;
    }

    private static String validasiTeks(
            String nilai, String namaField) {

        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(
                namaField + " tidak boleh kosong."
            );
        }

        return nilai.trim();
    }

    private static double validasiNominal(
            double nilai, String namaField) {

        if (!Double.isFinite(nilai) || nilai < 0) {
            throw new IllegalArgumentException(
                namaField + " tidak boleh negatif " +
                "atau tidak valid."
            );
        }

        return Math.round(nilai * 100.0) / 100.0;
    }

    @Override
    public String toString() {

        return String.format(
            "Pesanan %s | Kasir: %s | Total: Rp%.0f | Status: %s",
            id,
            namaKasir,
            total,
            status
        );
    }
}
