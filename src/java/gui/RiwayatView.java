package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import model.Pesanan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Halaman Riwayat Transaksi & Laporan Harian (Khusus Admin).
 * Terhubung langsung dengan TransaksiRepository (data/transaksi.csv)
 * lengkap dengan filter tanggal dan tombol Lihat Struk.
 */
public class RiwayatView extends BorderPane {

    private static final DateTimeFormatter FMT_JAM = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final AppContext ctx;
    private final Consumer<Pesanan> onOpenReceipt;

    private String activePreset = "Semua"; // Semua | Hari Ini | 7 Hari | Bulan Ini | Tanggal
    private LocalDate pickedDate = null;

    private Label totalRevenueLbl;
    private Label totalRevenueSubLbl;
    private Label totalTrxLbl;
    private Label totalTrxSubLbl;
    private Label topMenuLbl;
    private Label topMenuSubLbl;
    private VBox tableRowsBox;

    public RiwayatView(
            AppContext ctx,
            Consumer<String> onNavigate,
            Consumer<Pesanan> onOpenReceipt,
            Runnable onLogoutClick
    ) {
        this.ctx = ctx;
        this.onOpenReceipt = onOpenReceipt;

        setTop(UiComponents.createGlobalHeader(ctx, "Riwayat", onNavigate, onLogoutClick));

        VBox body = new VBox(14);
        body.setPadding(new Insets(18, 24, 20, 24));
        body.setStyle("-fx-background-color: #F4F7FA;");

        // Header + Date Picker & Presets
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Riwayat Transaksi & Laporan Harian");
        title.getStyleClass().add("page-title");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Pilih Tanggal");
        datePicker.setPrefWidth(170);

        Button btnAll = new Button("Semua");
        Button btnToday = new Button("Hari Ini");
        Button btn7Days = new Button("7 Hari");
        Button btnMonth = new Button("Bulan Ini");

        Runnable syncBtns = () -> {
            stylePreset(btnAll, "Semua".equals(activePreset));
            stylePreset(btnToday, "Hari Ini".equals(activePreset));
            stylePreset(btn7Days, "7 Hari".equals(activePreset));
            stylePreset(btnMonth, "Bulan Ini".equals(activePreset));
        };

        btnAll.setOnAction(e -> { activePreset = "Semua"; pickedDate = null; datePicker.setValue(null); syncBtns.run(); refreshData(); });
        btnToday.setOnAction(e -> { activePreset = "Hari Ini"; pickedDate = LocalDate.now(); datePicker.setValue(pickedDate); syncBtns.run(); refreshData(); });
        btn7Days.setOnAction(e -> { activePreset = "7 Hari"; pickedDate = null; datePicker.setValue(null); syncBtns.run(); refreshData(); });
        btnMonth.setOnAction(e -> { activePreset = "Bulan Ini"; pickedDate = null; datePicker.setValue(null); syncBtns.run(); refreshData(); });
        datePicker.setOnAction(e -> {
            if (datePicker.getValue() != null) {
                pickedDate = datePicker.getValue();
                activePreset = "Tanggal";
                syncBtns.run();
                refreshData();
            }
        });
        syncBtns.run();

        HBox controls = new HBox(8, datePicker, btnAll, btnToday, btn7Days, btnMonth);
        controls.setAlignment(Pos.CENTER_RIGHT);

        topRow.getChildren().addAll(title, UiComponents.createSpacer(), controls);

        // 3 Kartu Ringkasan Bersih & Faktual (tanpa badge SaaS hype)
        HBox kpiRow = new HBox(16);
        totalRevenueLbl = new Label("Rp 0");
        totalRevenueSubLbl = new Label("Semua periode");
        totalTrxLbl = new Label("0 Transaksi");
        totalTrxSubLbl = new Label("Tunai | Non-Tunai");
        topMenuLbl = new Label("-");
        topMenuSubLbl = new Label("Berdasarkan penjualan sesi");

        kpiRow.getChildren().addAll(
                buildKpiCard("TOTAL PENDAPATAN", totalRevenueLbl, totalRevenueSubLbl),
                buildKpiCard("TOTAL TRANSAKSI", totalTrxLbl, totalTrxSubLbl),
                buildKpiCard("MENU TERLARIS", topMenuLbl, topMenuSubLbl)
        );

        // Tabel Riwayat Transaksi
        VBox tableCard = new VBox(0);
        tableCard.getStyleClass().add("surface-card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox tableHeader = new HBox(10);
        tableHeader.getStyleClass().add("table-header-row");
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        tableHeader.getChildren().addAll(
                hdrCell("ID TRANSAKSI", 210),
                hdrCell("WAKTU", 120),
                hdrCell("KASIR", 170),
                hdrCell("METODE", 110),
                hdrCell("SUBTOTAL / PB1 / DISKON", 230),
                hdrCell("TOTAL", 130),
                hdrCell("AKSI", 130)
        );

        tableRowsBox = new VBox(0);
        ScrollPane scroll = new ScrollPane(tableRowsBox);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        tableCard.getChildren().addAll(tableHeader, scroll);
        body.getChildren().addAll(topRow, kpiRow, tableCard);
        setCenter(body);

        refreshData();
    }

    private VBox buildKpiCard(String label, Label valueLbl, Label subLbl) {
        VBox card = new VBox(6);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(16, 20, 16, 20));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        Label k = new Label(label);
        k.getStyleClass().add("caption-micro");
        k.setStyle("-fx-font-weight: bold;");

        valueLbl.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        subLbl.getStyleClass().add("caption-micro");

        card.getChildren().addAll(k, valueLbl, subLbl);
        return card;
    }

    private Label hdrCell(String text, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        l.setMinWidth(width);
        l.setPrefWidth(width);
        return l;
    }

    private void refreshData() {
        List<Pesanan> all = ctx.getTransaksiRepository().findAll();
        List<Pesanan> filtered = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Pesanan p : all) {
            LocalDate d = p.getWaktu().toLocalDate();
            boolean keep = switch (activePreset) {
                case "Hari Ini" -> d.equals(today);
                case "7 Hari" -> !d.isBefore(today.minusDays(6));
                case "Bulan Ini" -> d.getYear() == today.getYear() && d.getMonth() == today.getMonth();
                case "Tanggal" -> pickedDate == null || d.equals(pickedDate);
                default -> true;
            };
            if (keep) filtered.add(p);
        }

        // Terbaru di atas
        Collections.reverse(filtered);

        double totalRev = 0.0;
        int cashCount = 0;
        int nonCashCount = 0;
        for (Pesanan p : filtered) {
            totalRev += p.getTotal();
            if ("Tunai".equalsIgnoreCase(p.getMetodeBayar()) || "Cash".equalsIgnoreCase(p.getMetodeBayar())) {
                cashCount++;
            } else {
                nonCashCount++;
            }
        }

        totalRevenueLbl.setText(UiComponents.formatRupiah(totalRev));
        totalRevenueSubLbl.setText(pickedDate != null
                ? pickedDate.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", AppContext.LOCALE_ID))
                : "Filter: " + activePreset);
        totalTrxLbl.setText(filtered.size() + " Transaksi");
        totalTrxSubLbl.setText(cashCount + " Tunai  |  " + nonCashCount + " Non-Tunai");

        String topName = ctx.getTopSellingProductName();
        int topQty = ctx.getTopSellingProductQty();
        topMenuLbl.setText(topName);
        topMenuSubLbl.setText(topQty > 0 ? topQty + " porsi terjual sesi ini" : "Data dari katalog aktif");

        // Render rows
        tableRowsBox.getChildren().clear();
        if (filtered.isEmpty()) {
            Label empty = new Label("Belum ada transaksi tersimpan pada periode ini.");
            empty.getStyleClass().add("muted-text");
            empty.setPadding(new Insets(28, 20, 28, 20));
            tableRowsBox.getChildren().add(empty);
            return;
        }

        for (Pesanan p : filtered) {
            tableRowsBox.getChildren().add(buildHistoryRow(p));
        }
    }

    private HBox buildHistoryRow(Pesanan p) {
        HBox row = new HBox(10);
        row.getStyleClass().add("table-data-row");
        row.setAlignment(Pos.CENTER_LEFT);

        Label idLbl = new Label(p.getId());
        idLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        idLbl.setMinWidth(210);
        idLbl.setPrefWidth(210);

        Label timeLbl = new Label(p.getWaktu().format(FMT_JAM));
        timeLbl.getStyleClass().add("muted-text");
        timeLbl.setMinWidth(120);
        timeLbl.setPrefWidth(120);

        Label kasirLbl = new Label(p.getNamaKasir());
        kasirLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        kasirLbl.setMinWidth(170);
        kasirLbl.setPrefWidth(170);

        HBox methWrap = new HBox(UiComponents.createBadge(p.getMetodeBayar(), "badge-success"));
        methWrap.setMinWidth(110);
        methWrap.setPrefWidth(110);
        methWrap.setAlignment(Pos.CENTER_LEFT);

        Label breakdownLbl = new Label(String.format(
                "%s | PB1 %s | Disc %s",
                UiComponents.formatRupiah(p.getSubtotal()),
                UiComponents.formatRupiah(p.getPb1()),
                UiComponents.formatRupiah(p.getDiskon())
        ));
        breakdownLbl.getStyleClass().add("caption-micro");
        breakdownLbl.setMinWidth(230);
        breakdownLbl.setPrefWidth(230);

        Label totalLbl = new Label(UiComponents.formatRupiah(p.getTotal()));
        totalLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        totalLbl.setMinWidth(130);
        totalLbl.setPrefWidth(130);

        Button strukBtn = new Button("Lihat Struk");
        strukBtn.setStyle("-fx-background-color: #F0F7FC; -fx-border-color: #3A79A6; -fx-text-fill: #1A6BA4; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 7; -fx-border-radius: 7; -fx-padding: 6 12; -fx-cursor: hand;");
        strukBtn.setOnAction(e -> onOpenReceipt.accept(p));

        HBox actWrap = new HBox(strukBtn);
        actWrap.setMinWidth(130);
        actWrap.setPrefWidth(130);
        actWrap.setAlignment(Pos.CENTER_LEFT);

        row.getChildren().addAll(idLbl, timeLbl, kasirLbl, methWrap, breakdownLbl, totalLbl, actWrap);
        return row;
    }

    private static void stylePreset(Button btn, boolean active) {
        btn.getStyleClass().removeAll("filter-chip", "filter-chip-active");
        btn.getStyleClass().add("filter-chip");
        if (active) btn.getStyleClass().add("filter-chip-active");
    }
}
