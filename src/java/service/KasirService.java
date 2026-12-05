
package service;

import discount.Diskon;

import exception.DataTidakValidException;
import exception.StokHabisException;
import exception.UangKurangException;

import model.ItemPesanan;
import model.Pesanan;
import model.Produk;

import payment.Pembayaran;
import payment.Tunai;

import repository.ProdukRepository;
import repository.TransaksiRepository;

import util.StrukPrinter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Service utama untuk mengelola proses transaksi kasir.
 *
 * Bertanggung jawab atas:
 * - Validasi transaksi
 * - Perhitungan subtotal, PB1, diskon, dan total
 * - Validasi pembayaran
 * - Pengurangan dan penyimpanan stok
 * - Penyimpanan transaksi
 * - Pencetakan struk
 * - Penambahan pesanan ke antrian barista
 */
public class KasirService {

    private static final double PERSENTASE_PB1 = 0.10;

    // Mencegah transaksi bersamaan mengubah stok secara
    // tidak konsisten dalam aplikasi yang sama.
    private static final Object KUNCI_STOK = new Object();

    private static final AtomicLong NOMOR_TRANSAKSI =
            new AtomicLong(0);

    private static final DateTimeFormatter FORMAT_ID =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final ProdukRepository produkRepository;
    private final TransaksiRepository transaksiRepository;
    private final StrukPrinter strukPrinter;
    private final AntrianService antrianService;

    /**
     * Constructor dengan dependency injection.
     *
     * AntrianService harus merupakan instance yang sama
     * dengan yang digunakan MainApp untuk menjalankan Barista.
     */
    public KasirService(
            ProdukRepository produkRepository,
            TransaksiRepository transaksiRepository,
            StrukPrinter strukPrinter,
            AntrianService antrianService) {

        if (produkRepository == null
                || transaksiRepository == null
                || strukPrinter == null
                || antrianService == null) {

            throw new IllegalArgumentException(
                "Dependency KasirService tidak boleh null."
            );
        }

        this.produkRepository = produkRepository;
        this.transaksiRepository = transaksiRepository;
        this.strukPrinter = strukPrinter;
        this.antrianService = antrianService;
    }

    /**
     * Memproses transaksi pelanggan sampai masuk ke antrian.
     *
     * @param namaKasir nama kasir yang melayani transaksi
     * @param items daftar item pesanan
     * @param diskon strategi diskon yang digunakan
     * @param metode metode pembayaran
     * @param uangDibayar nominal pembayaran pelanggan
     * @return objek Pesanan yang berhasil dibuat
     */
    public Pesanan buatPesanan(
            String namaKasir,
            List<ItemPesanan> items,
            Diskon diskon,
            Pembayaran metode,
            double uangDibayar)
            throws StokHabisException, UangKurangException {

        // 1. Validasi data awal.
        validasiInput(
            namaKasir,
            items,
            diskon,
            metode,
            uangDibayar
        );

        // 2. Hitung subtotal dari seluruh item.
        double subtotal = 0.0;

        for (ItemPesanan item : items) {
            subtotal += item.getSubtotal();
        }

        subtotal = pembulatan(subtotal);

        // 3. Hitung PB1 sebesar 10% dari subtotal.
        double pb1 = pembulatan(
            subtotal * PERSENTASE_PB1
        );

        // 4. Hitung diskon berdasarkan subtotal.
        double nominalDiskon =
                diskon.hitungDiskon(subtotal);

        if (!Double.isFinite(nominalDiskon)
                || nominalDiskon < 0
                || nominalDiskon > subtotal) {

            throw new DataTidakValidException(
                "Nominal diskon tidak valid."
            );
        }

        nominalDiskon = pembulatan(nominalDiskon);

        // 5. Hitung total pembayaran.
        double total = pembulatan(
            subtotal + pb1 - nominalDiskon
        );

        if (!Double.isFinite(total) || total < 0) {
            throw new DataTidakValidException(
                "Total pembayaran tidak valid."
            );
        }

        // Menggabungkan jumlah item yang menggunakan
        // objek produk yang sama.
        Map<Produk, Integer> jumlahPerProduk =
                kelompokkanProduk(items);

        Pesanan pesanan;

        // 6. Validasi stok, pembayaran, dan pengurangan stok
        // dilakukan dalam satu bagian kritis.
        synchronized (KUNCI_STOK) {

            // Periksa ketersediaan semua produk terlebih dahulu.
            validasiStok(jumlahPerProduk);

            // 7. Memproses pembayaran.
            boolean pembayaranBerhasil =
                    metode.bayar(total, uangDibayar);

            if (!pembayaranBerhasil) {
                throw new DataTidakValidException(
                    "Pembayaran tidak berhasil diproses."
                );
            }

            double kembalian = 0.0;

            if (metode instanceof Tunai) {
                kembalian =
                    ((Tunai) metode).getKembalian();
            }

            // 8. Kurangi stok semua produk.
            List<Produk> produkBerhasilDikurangi =
                    new ArrayList<>();

            try {

                for (Map.Entry<Produk, Integer> entry
                        : jumlahPerProduk.entrySet()) {

                    Produk produk = entry.getKey();
                    int jumlah = entry.getValue();

                    boolean berhasil =
                            produk.kurangiStok(jumlah);

                    if (!berhasil) {
                        throw new StokHabisException(
                            produk.getNama(),
                            produk.getStok(),
                            jumlah
                        );
                    }

                    produkBerhasilDikurangi.add(produk);
                }

            } catch (StokHabisException e) {

                // Kembalikan stok yang sudah sempat dikurangi
                // apabila terjadi kegagalan pada produk berikutnya.
                for (int i = produkBerhasilDikurangi.size() - 1;
                        i >= 0; i--) {

                    Produk produk =
                            produkBerhasilDikurangi.get(i);

                    int jumlah =
                            jumlahPerProduk.get(produk);

                    produk.tambahStok(jumlah);
                }

                throw e;
            }

            // 9. Simpan perubahan stok ke menu.csv.
            for (Produk produk : jumlahPerProduk.keySet()) {
                produkRepository.save(produk);
            }

            // 10. Buat objek transaksi.
            LocalDateTime waktu = LocalDateTime.now();

            String idPesanan = buatIdPesanan(waktu);

            pesanan = new Pesanan(
                idPesanan,
                namaKasir,
                waktu,
                items,
                subtotal,
                pb1,
                nominalDiskon,
                total,
                metode.getNama(),
                uangDibayar,
                kembalian
            );
        }

        // 11. Simpan transaksi ke transaksi.csv.
        transaksiRepository.save(pesanan);

        // 12. Cetak struk ke folder struk/.
        strukPrinter.cetakStruk(pesanan);

        // 13. Masukkan pesanan ke antrian barista.
        antrianService.tambahKeAntrian(pesanan);

        return pesanan;
    }

    /**
     * Memeriksa kelengkapan input transaksi.
     */
    private void validasiInput(
            String namaKasir,
            List<ItemPesanan> items,
            Diskon diskon,
            Pembayaran metode,
            double uangDibayar) {

        if (namaKasir == null || namaKasir.isBlank()) {
            throw new DataTidakValidException(
                "Nama kasir tidak boleh kosong."
            );
        }

        if (items == null || items.isEmpty()) {
            throw new DataTidakValidException(
                "Keranjang pesanan masih kosong."
            );
        }

        if (diskon == null) {
            throw new DataTidakValidException(
                "Strategi diskon belum dipilih."
            );
        }

        if (metode == null) {
            throw new DataTidakValidException(
                "Metode pembayaran belum dipilih."
            );
        }

        if (!Double.isFinite(uangDibayar)
                || uangDibayar < 0) {

            throw new DataTidakValidException(
                "Nominal pembayaran tidak valid."
            );
        }

        for (ItemPesanan item : items) {

            if (item == null) {
                throw new DataTidakValidException(
                    "Item pesanan tidak boleh kosong."
                );
            }

            if (item.getProduk() == null) {
                throw new DataTidakValidException(
                    "Produk dalam keranjang tidak valid."
                );
            }

            if (item.getJumlah() <= 0) {
                throw new DataTidakValidException(
                    "Jumlah pesanan harus lebih dari 0."
                );
            }
        }
    }

    /**
     * Mengelompokkan jumlah pesanan berdasarkan objek produk.
     *
     * Berguna ketika produk yang sama muncul dalam
     * lebih dari satu baris keranjang.
     */
    private Map<Produk, Integer> kelompokkanProduk(
            List<ItemPesanan> items) {

        Map<Produk, Integer> hasil =
                new LinkedHashMap<>();

        try {
            for (ItemPesanan item : items) {

                Produk produk = item.getProduk();

                int jumlahSebelumnya =
                        hasil.getOrDefault(produk, 0);

                int jumlahBaru = Math.addExact(
                    jumlahSebelumnya,
                    item.getJumlah()
                );

                hasil.put(produk, jumlahBaru);
            }

        } catch (ArithmeticException e) {

            throw new DataTidakValidException(
                "Jumlah total pesanan terlalu besar.",
                e
            );
        }

        return hasil;
    }

    /**
     * Memeriksa stok seluruh produk sebelum dikurangi.
     */
    private void validasiStok(
            Map<Produk, Integer> jumlahPerProduk)
            throws StokHabisException {

        for (Map.Entry<Produk, Integer> entry
                : jumlahPerProduk.entrySet()) {

            Produk produk = entry.getKey();
            int jumlahDiminta = entry.getValue();

            if (produk.getStok() < jumlahDiminta) {

                throw new StokHabisException(
                    produk.getNama(),
                    produk.getStok(),
                    jumlahDiminta
                );
            }
        }
    }

    /**
     * Membuat ID transaksi yang unik dalam proses aplikasi.
     */
    private String buatIdPesanan(LocalDateTime waktu) {

        long nomor = NOMOR_TRANSAKSI.incrementAndGet();

        return "TRX-" +
                waktu.format(FORMAT_ID) +
                "-" +
                nomor;
    }

    /**
     * Pembulatan nominal sampai dua angka desimal.
     */
    private double pembulatan(double nilai) {
        return Math.round(nilai * 100.0) / 100.0;
    }
}
