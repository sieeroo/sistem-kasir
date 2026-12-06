package gui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import model.ItemPesanan;
import model.Pesanan;
import model.Produk;
import model.User;
import repository.ProdukRepository;
import repository.TransaksiRepository;
import repository.UserRepository;
import service.AntrianService;
import service.KasirService;
import util.StrukPrinter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Konteks terpusat layer GUI yang menghubungkan seluruh halaman UI
 * dengan backend repository & service tanpa mengubah kode backend.
 */
public class AppContext {

    public static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    public static final DateTimeFormatter FMT_HARI_TANGGAL =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOCALE_ID);
    public static final DateTimeFormatter FMT_TANGGAL_SINGKAT =
            DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", LOCALE_ID);
    public static final DateTimeFormatter FMT_JAM_DETIK =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final DateTimeFormatter FMT_JAM_MENIT =
            DateTimeFormatter.ofPattern("HH:mm 'WIB'");

    private final UserRepository userRepository;
    private final ProdukRepository produkRepository;
    private final TransaksiRepository transaksiRepository;
    private final StrukPrinter strukPrinter;
    private final AntrianService antrianService;
    private final KasirService kasirService;

    private User currentUser;
    private final List<ItemPesanan> keranjang = new ArrayList<>();
    private String draftNamaCustomer = "";
    private String draftTipePesanan = "Dine In";

    /** Metadata UI tambahan per pesanan (nama customer & Dine In/Takeaway) tanpa mengubah model backend. */
    private final Map<String, OrderMeta> orderMetaMap = new ConcurrentHashMap<>();

    /** Penghitung penjualan produk untuk section Best Seller dinamis. */
    private final Map<String, Integer> salesCountByProductId = new ConcurrentHashMap<>();

    /** Listener real-time update antrian dari background thread Barista. */
    private final List<Runnable> antrianListeners = new ArrayList<>();

    /** Shared real-time clock Timeline (update tiap 1 detik). */
    private Timeline clockTimeline;
    private final List<BiConsumer<LocalDateTime, String>> clockListeners = new ArrayList<>();

    public AppContext() {
        this.userRepository = new UserRepository();
        this.produkRepository = new ProdukRepository();
        this.transaksiRepository = new TransaksiRepository();
        this.strukPrinter = new StrukPrinter();
        this.antrianService = new AntrianService();
        this.kasirService = new KasirService(
                produkRepository,
                transaksiRepository,
                strukPrinter,
                antrianService
        );
    }

    public void startServices() {
        // Mulai 2 thread Barista dari AntrianService
        antrianService.mulaiBarista(this::notifyAntrianUpdated);

        // Mulai jam real-time setiap detik
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> tickClock()));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    private void tickClock() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(FMT_JAM_DETIK);
        for (BiConsumer<LocalDateTime, String> listener : new ArrayList<>(clockListeners)) {
            listener.accept(now, timeStr);
        }
    }

    public void addClockListener(BiConsumer<LocalDateTime, String> listener) {
        clockListeners.add(listener);
        LocalDateTime now = LocalDateTime.now();
        listener.accept(now, now.format(FMT_JAM_DETIK));
    }

    public void clearClockListeners() {
        clockListeners.clear();
    }

    public void addAntrianListener(Runnable listener) {
        antrianListeners.add(listener);
    }

    public void removeAntrianListener(Runnable listener) {
        antrianListeners.remove(listener);
    }

    private void notifyAntrianUpdated() {
        Runnable task = () -> {
            for (Runnable r : new ArrayList<>(antrianListeners)) {
                r.run();
            }
        };
        if (Platform.isFxApplicationThread()) {
            task.run();
        } else {
            Platform.runLater(task);
        }
    }

    public void shutdown() {
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
        clockListeners.clear();
        antrianListeners.clear();
        antrianService.shutdown();
    }

    // ==================== AUTH & ROLE ====================

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isAdmin() {
        if (currentUser == null) return false;
        String u = currentUser.getUsername().toLowerCase(Locale.ROOT);
        String n = currentUser.getNamaLengkap().toLowerCase(Locale.ROOT);
        return u.equals("admin") || u.startsWith("admin") || n.contains("admin");
    }

    public String getRoleLabel() {
        return isAdmin() ? "Admin" : "Kasir";
    }

    public String getDisplayNameShort() {
        if (currentUser == null) return "Kasir";
        String full = currentUser.getNamaLengkap().trim();
        int sp = full.indexOf(' ');
        return sp > 0 ? full.substring(0, sp) : full;
    }

    // ==================== CART & ORDER META ====================

    public List<ItemPesanan> getKeranjang() {
        return keranjang;
    }

    public void clearKeranjang() {
        keranjang.clear();
        draftNamaCustomer = "";
        draftTipePesanan = "Dine In";
    }

    public String getDraftNamaCustomer() {
        return draftNamaCustomer;
    }

    public void setDraftNamaCustomer(String draftNamaCustomer) {
        this.draftNamaCustomer = draftNamaCustomer == null ? "" : draftNamaCustomer;
    }

    public String getDraftTipePesanan() {
        return draftTipePesanan;
    }

    public void setDraftTipePesanan(String draftTipePesanan) {
        this.draftTipePesanan = (draftTipePesanan == null || draftTipePesanan.isBlank()) ? "Dine In" : draftTipePesanan;
    }

    public void recordOrderMeta(Pesanan pesanan, String customerName, String tipePesanan) {
        String cleanCust = (customerName == null || customerName.isBlank()) ? "Pelanggan" : customerName.trim();
        String cleanTipe = (tipePesanan == null || tipePesanan.isBlank()) ? "Dine In" : tipePesanan.trim();
        orderMetaMap.put(pesanan.getId(), new OrderMeta(cleanCust, cleanTipe));

        for (ItemPesanan item : pesanan.getItems()) {
            String pid = item.getProduk().getId();
            salesCountByProductId.merge(pid, item.getJumlah(), Integer::sum);
        }
    }

    public OrderMeta getOrderMeta(String pesananId) {
        return orderMetaMap.getOrDefault(pesananId, new OrderMeta("Pelanggan", "Dine In"));
    }

    /**
     * Menghitung daftar produk Best Seller secara dinamis dari data penjualan sesi
     * (jika belum ada transaksi, fallback ke 3 produk teratas yang tersedia dari repository).
     */
    public List<Produk> getBestSellers(List<Produk> allProduk, int limit) {
        List<Produk> sorted = new ArrayList<>(allProduk);
        if (!salesCountByProductId.isEmpty()) {
            sorted.sort((a, b) -> {
                int ca = salesCountByProductId.getOrDefault(a.getId(), 0);
                int cb = salesCountByProductId.getOrDefault(b.getId(), 0);
                return Integer.compare(cb, ca);
            });
        }
        List<Produk> result = new ArrayList<>();
        for (Produk p : sorted) {
            if (result.size() >= limit) break;
            if (p.getStok() > 0) {
                result.add(p);
            }
        }
        if (result.isEmpty()) {
            for (int i = 0; i < Math.min(limit, sorted.size()); i++) {
                result.add(sorted.get(i));
            }
        }
        return result;
    }

    public String getTopSellingProductName() {
        if (salesCountByProductId.isEmpty()) {
            List<Produk> all = produkRepository.findAll();
            return all.isEmpty() ? "-" : all.get(0).getNama();
        }
        String topId = null;
        int maxQty = -1;
        for (Map.Entry<String, Integer> e : salesCountByProductId.entrySet()) {
            if (e.getValue() > maxQty) {
                maxQty = e.getValue();
                topId = e.getKey();
            }
        }
        if (topId == null) return "-";
        for (Produk p : produkRepository.findAll()) {
            if (p.getId().equals(topId)) {
                return p.getNama();
            }
        }
        return topId;
    }

    public int getTopSellingProductQty() {
        int maxQty = 0;
        for (int q : salesCountByProductId.values()) {
            if (q > maxQty) maxQty = q;
        }
        return maxQty;
    }

    // ==================== GETTERS BACKEND ====================

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public ProdukRepository getProdukRepository() {
        return produkRepository;
    }

    public TransaksiRepository getTransaksiRepository() {
        return transaksiRepository;
    }

    public StrukPrinter getStrukPrinter() {
        return strukPrinter;
    }

    public AntrianService getAntrianService() {
        return antrianService;
    }

    public KasirService getKasirService() {
        return kasirService;
    }

    public record OrderMeta(String customerName, String tipePesanan) {}
}
