package test;

import discount.DiskonMember;
import discount.TanpaDiskon;
import exception.StokHabisException;
import exception.UangKurangException;
import model.ItemPesanan;
import model.Minuman;
import model.Pesanan;
import model.Produk;
import payment.Tunai;
import repository.ProdukRepository;
import repository.TransaksiRepository;
import service.AntrianService;
import service.KasirService;
import util.StrukPrinter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KasirServiceTest {

    private ProdukRepositoryPalsu produkRepository;
    private TransaksiRepositoryPalsu transaksiRepository;
    private StrukPrinterPalsu strukPrinter;
    private AntrianServicePalsu antrianService;
    private KasirService kasirService;

    @BeforeEach
    void setUp() {
        produkRepository = new ProdukRepositoryPalsu();
        transaksiRepository = new TransaksiRepositoryPalsu();
        strukPrinter = new StrukPrinterPalsu();
        antrianService = new AntrianServicePalsu();

        kasirService = new KasirService(
                produkRepository,
                transaksiRepository,
                strukPrinter,
                antrianService
        );
    }

    @AfterEach
    void tearDown() {
        antrianService.shutdown();
    }

    @Test
    void buatPesananMenghitungTotalTanpaDiskon() throws Exception {
        Minuman produk = produkEspresso(10);
        ItemPesanan item = new ItemPesanan(
                produk,
                Minuman.VARIAN_REGULAR,
                2,
                ""
        );

        Pesanan pesanan = kasirService.buatPesanan(
                "Rafi Biru Satria",
                List.of(item),
                new TanpaDiskon(),
                new Tunai(),
                40_000.0
        );

        assertAll("Rincian perhitungan transaksi",
                () -> assertEquals(36_000.0, pesanan.getSubtotal(), 0.001),
                () -> assertEquals(3_600.0, pesanan.getPb1(), 0.001),
                () -> assertEquals(0.0, pesanan.getDiskon(), 0.001),
                () -> assertEquals(39_600.0, pesanan.getTotal(), 0.001),
                () -> assertEquals(40_000.0, pesanan.getUangDibayar(), 0.001),
                () -> assertEquals(400.0, pesanan.getKembalian(), 0.001),
                () -> assertEquals("Tunai", pesanan.getMetodeBayar())
        );

        assertAll("Efek transaksi berhasil",
                () -> assertEquals(8, produk.getStok()),
                () -> assertEquals(1, produkRepository.produkTersimpan.size()),
                () -> assertSame(pesanan, transaksiRepository.pesananTersimpan),
                () -> assertSame(pesanan, strukPrinter.pesananDicetak),
                () -> assertSame(pesanan, antrianService.pesananDitambahkan)
        );
    }

    @Test
    void buatPesananMenerapkanDiskonMemberSepuluhPersen() throws Exception {
        Minuman produk = produkEspresso(10);
        ItemPesanan item = new ItemPesanan(
                produk,
                Minuman.VARIAN_REGULAR,
                2,
                ""
        );

        Pesanan pesanan = kasirService.buatPesanan(
                "Rafi Biru Satria",
                List.of(item),
                new DiskonMember(),
                new Tunai(),
                40_000.0
        );

        assertAll("Perhitungan diskon member",
                () -> assertEquals(36_000.0, pesanan.getSubtotal(), 0.001),
                () -> assertEquals(3_600.0, pesanan.getPb1(), 0.001),
                () -> assertEquals(3_600.0, pesanan.getDiskon(), 0.001),
                () -> assertEquals(36_000.0, pesanan.getTotal(), 0.001),
                () -> assertEquals(4_000.0, pesanan.getKembalian(), 0.001)
        );
    }

    @Test
    void buatPesananMenolakPembayaranYangKurang() {
        Minuman produk = produkEspresso(10);
        ItemPesanan item = new ItemPesanan(
                produk,
                Minuman.VARIAN_REGULAR,
                1,
                ""
        );

        assertThrows(UangKurangException.class, () ->
                kasirService.buatPesanan(
                        "Rafi Biru Satria",
                        List.of(item),
                        new TanpaDiskon(),
                        new Tunai(),
                        10_000.0
                )
        );

        assertAll("Transaksi gagal tidak boleh mengubah data",
                () -> assertEquals(10, produk.getStok()),
                () -> assertDaftarKosong(produkRepository.produkTersimpan),
                () -> assertNull(transaksiRepository.pesananTersimpan),
                () -> assertNull(strukPrinter.pesananDicetak),
                () -> assertNull(antrianService.pesananDitambahkan)
        );
    }

    @Test
    void buatPesananMenolakStokYangTidakMencukupi() {
        Minuman produk = produkEspresso(1);
        ItemPesanan item = new ItemPesanan(
                produk,
                Minuman.VARIAN_REGULAR,
                2,
                ""
        );

        assertThrows(StokHabisException.class, () ->
                kasirService.buatPesanan(
                        "Rafi Biru Satria",
                        List.of(item),
                        new TanpaDiskon(),
                        new Tunai(),
                        100_000.0
                )
        );

        assertAll("Stok tidak cukup tidak boleh memproses transaksi",
                () -> assertEquals(1, produk.getStok()),
                () -> assertDaftarKosong(produkRepository.produkTersimpan),
                () -> assertNull(transaksiRepository.pesananTersimpan),
                () -> assertNull(strukPrinter.pesananDicetak),
                () -> assertNull(antrianService.pesananDitambahkan)
        );
    }

    private Minuman produkEspresso(int stok) {
        return new Minuman(
                "D001",
                "Espresso",
                18_000.0,
                "Kopi",
                stok
        );
    }

    private void assertDaftarKosong(List<?> daftar) {
        assertTrue(daftar.isEmpty(), "Tidak boleh ada data yang disimpan");
    }

    private static class ProdukRepositoryPalsu extends ProdukRepository {
        private final List<Produk> produkTersimpan = new ArrayList<>();

        @Override
        public void save(Produk item) {
            produkTersimpan.add(item);
        }
    }

    private static class TransaksiRepositoryPalsu extends TransaksiRepository {
        private Pesanan pesananTersimpan;

        @Override
        public void save(Pesanan item) {
            pesananTersimpan = item;
        }
    }

    private static class StrukPrinterPalsu extends StrukPrinter {
        private Pesanan pesananDicetak;

        @Override
        public File cetakStruk(Pesanan pesanan) {
            pesananDicetak = pesanan;
            return new File("struk-uji-tidak-dibuat.txt");
        }
    }

    private static class AntrianServicePalsu extends AntrianService {
        private Pesanan pesananDitambahkan;

        @Override
        public void tambahKeAntrian(Pesanan pesanan) {
            pesananDitambahkan = pesanan;
        }
    }
}