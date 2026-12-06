package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import model.ItemPesanan;
import model.Pesanan;
import model.StatusPesanan;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Halaman Antrian Pesanan Real-Time (terhubung langsung ke AntrianService & Barista threads).
 * Seluruh pembaruan dari thread Barista dikirim lewat Platform.runLater() di AppContext.
 */
public class AntrianView extends BorderPane {

    private static final DateTimeFormatter FMT_JAM = DateTimeFormatter.ofPattern("HH:mm 'WIB'");

    private final AppContext ctx;
    private final Runnable antrianListener;

    private Label badgeWaitLbl;
    private Label badgeProcLbl;
    private Label badgeDoneLbl;

    private HBox baristaCardsRow;
    private VBox colWaitItems;
    private VBox colProcItems;
    private VBox colDoneItems;
    private Label cntWaitLbl;
    private Label cntProcLbl;
    private Label cntDoneLbl;

    public AntrianView(AppContext ctx, Consumer<String> onNavigate, Runnable onLogoutClick) {
        this.ctx = ctx;

        setTop(UiComponents.createGlobalHeader(ctx, "Antrian", onNavigate, onLogoutClick));

        VBox body = new VBox(14);
        body.setPadding(new Insets(16, 22, 18, 22));
        body.setStyle("-fx-background-color: #F4F7FA;");

        // Page Header Row
        HBox headRow = new HBox(10);
        headRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Antrian Pesanan");
        title.getStyleClass().add("page-title");

        badgeWaitLbl = UiComponents.createBadge("0 Menunggu", "badge-warning");
        badgeProcLbl = UiComponents.createBadge("0 Diproses", "badge-primary");
        badgeDoneLbl = UiComponents.createBadge("0 Selesai", "badge-success");
        HBox badges = new HBox(8, badgeWaitLbl, badgeProcLbl, badgeDoneLbl);
        badges.setAlignment(Pos.CENTER_RIGHT);

        headRow.getChildren().addAll(title, UiComponents.createSpacer(), badges);

        // Barista Status Row (2 Barista aktif sesuai AntrianService)
        baristaCardsRow = new HBox(16);

        // 3-Column Kanban Board: MENUNGGU | DIPROSES | SELESAI
        GridPane board = new GridPane();
        board.setHgap(16);
        VBox.setVgrow(board, Priority.ALWAYS);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.333);
            cc.setHgrow(Priority.ALWAYS);
            board.getColumnConstraints().add(cc);
        }
        RowConstraints rc = new RowConstraints();
        rc.setVgrow(Priority.ALWAYS);
        rc.setPercentHeight(100);
        board.getRowConstraints().add(rc);

        colWaitItems = new VBox(10);
        colProcItems = new VBox(10);
        colDoneItems = new VBox(10);
        cntWaitLbl = new Label("0");
        cntProcLbl = new Label("0");
        cntDoneLbl = new Label("0");

        board.add(buildKanbanColumn("MENUNGGU", "kanban-header-wait", "#B45309", cntWaitLbl, colWaitItems), 0, 0);
        board.add(buildKanbanColumn("DIPROSES", "kanban-header-proc", "#1A6BA4", cntProcLbl, colProcItems), 1, 0);
        board.add(buildKanbanColumn("SELESAI", "kanban-header-done", "#15803D", cntDoneLbl, colDoneItems), 2, 0);

        body.getChildren().addAll(headRow, baristaCardsRow, board);
        setCenter(body);

        this.antrianListener = this::refreshQueue;
        ctx.addAntrianListener(antrianListener);
        refreshQueue();
    }

    public void dispose() {
        ctx.removeAntrianListener(antrianListener);
    }

    private VBox buildKanbanColumn(String title, String headerStyle, String textHex, Label countLbl, VBox listContainer) {
        VBox col = new VBox(10);
        col.getStyleClass().add("kanban-col");

        HBox hdr = new HBox(8);
        hdr.getStyleClass().add(headerStyle);
        hdr.setAlignment(Pos.CENTER_LEFT);

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + textHex + ";");

        countLbl.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: " + textHex + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 2 9; -fx-background-radius: 99;");
        hdr.getChildren().addAll(t, UiComponents.createSpacer(), countLbl);

        listContainer.setPadding(new Insets(2, 2, 6, 2));
        ScrollPane scroll = new ScrollPane(listContainer);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        col.getChildren().addAll(hdr, scroll);
        return col;
    }

    public void refreshQueue() {
        List<Pesanan> all = ctx.getAntrianService().getDaftarAntrianAktif();

        List<Pesanan> waiting = new ArrayList<>();
        List<Pesanan> processing = new ArrayList<>();
        List<Pesanan> done = new ArrayList<>();

        for (Pesanan p : all) {
            if (p.getStatus() == StatusPesanan.MENUNGGU) waiting.add(p);
            else if (p.getStatus() == StatusPesanan.DIPROSES) processing.add(p);
            else done.add(p);
        }
        // Tampilkan yang paling baru selesai di paling atas
        Collections.reverse(done);

        badgeWaitLbl.setText(waiting.size() + " Menunggu");
        badgeProcLbl.setText(processing.size() + " Diproses");
        badgeDoneLbl.setText(done.size() + " Selesai");

        cntWaitLbl.setText(String.valueOf(waiting.size()));
        cntProcLbl.setText(String.valueOf(processing.size()));
        cntDoneLbl.setText(String.valueOf(done.size()));

        // Update 2 Kartu Barista (sesuai pool 2 Barista di AntrianService)
        baristaCardsRow.getChildren().clear();
        String[] baristaNames = {"Barista 1 - Raka", "Barista 2 - Sinta"};
        for (int i = 0; i < baristaNames.length; i++) {
            Pesanan assigned = i < processing.size() ? processing.get(i) : null;
            baristaCardsRow.getChildren().add(buildBaristaCard(baristaNames[i], assigned));
        }

        populateColumn(colWaitItems, waiting, "Belum ada pesanan menunggu", "badge-warning", "Menunggu");
        populateColumn(colProcItems, processing, "Belum ada pesanan diproses", "badge-primary", "Diproses");
        populateColumn(colDoneItems, done, "Belum ada pesanan selesai", "badge-success", "Siap");
    }

    private VBox buildBaristaCard(String baristaName, Pesanan activeOrder) {
        VBox card = new VBox(8);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(14, 16, 14, 16));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label nameLbl = new Label(baristaName);
        nameLbl.getStyleClass().add("card-title");

        Label statusBadge = activeOrder != null
                ? UiComponents.createBadge("Membuat " + shortId(activeOrder.getId()), "badge-warning")
                : UiComponents.createBadge("Tersedia", "badge-success");
        top.getChildren().addAll(nameLbl, UiComponents.createSpacer(), statusBadge);

        String detailStr;
        if (activeOrder != null) {
            AppContext.OrderMeta meta = ctx.getOrderMeta(activeOrder.getId());
            detailStr = meta.customerName() + " | " + summarizeItems(activeOrder);
        } else {
            detailStr = "Siap menerima pesanan berikutnya";
        }
        Label detailLbl = new Label(detailStr);
        detailLbl.getStyleClass().add("caption-micro");
        detailLbl.setWrapText(true);

        HBox progRow = new HBox(10);
        progRow.setAlignment(Pos.CENTER_LEFT);
        ProgressBar bar = new ProgressBar(activeOrder != null ? ProgressBar.INDETERMINATE_PROGRESS : 0.0);
        bar.setPrefHeight(8);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);

        Label etaLbl = new Label(activeOrder != null ? "Sedang dibuat" : "Idle");
        etaLbl.setStyle(activeOrder != null
                ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;"
                : "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
        progRow.getChildren().addAll(bar, etaLbl);

        card.getChildren().addAll(top, detailLbl, progRow);
        return card;
    }

    private void populateColumn(VBox container, List<Pesanan> orders, String emptyMsg, String badgeClass, String statusText) {
        container.getChildren().clear();
        if (orders.isEmpty()) {
            Label empty = new Label(emptyMsg);
            empty.getStyleClass().add("caption-micro");
            empty.setPadding(new Insets(16, 8, 16, 8));
            container.getChildren().add(empty);
            return;
        }
        for (Pesanan p : orders) {
            container.getChildren().add(buildOrderCard(p, badgeClass, statusText));
        }
    }

    private VBox buildOrderCard(Pesanan p, String statusBadgeClass, String statusLabel) {
        VBox card = new VBox(8);
        card.getStyleClass().add("order-card");

        AppContext.OrderMeta meta = ctx.getOrderMeta(p.getId());

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label idLbl = new Label(shortId(p.getId()));
        idLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Label custLbl = new Label(meta.customerName());
        custLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label tipeBadge = UiComponents.createBadge(
                meta.tipePesanan(),
                "Dine In".equalsIgnoreCase(meta.tipePesanan()) ? "badge-primary" : "badge-neutral"
        );
        top.getChildren().addAll(idLbl, custLbl, UiComponents.createSpacer(), tipeBadge);

        VBox itemsWrap = new VBox(3);
        for (ItemPesanan item : p.getItems()) {
            StringBuilder line = new StringBuilder();
            line.append(item.getJumlah()).append("x ").append(item.getProduk().getNama())
                    .append(" (").append(item.getVarian());
            if (item.getCatatan() != null && !item.getCatatan().isBlank()) {
                line.append(" | ").append(item.getCatatan());
            }
            line.append(")");
            Label itLbl = new Label(line.toString());
            itLbl.getStyleClass().add("caption-micro");
            itLbl.setWrapText(true);
            itemsWrap.getChildren().add(itLbl);
        }

        HBox foot = new HBox(8);
        foot.setAlignment(Pos.CENTER_LEFT);
        Label timeLbl = new Label("Masuk " + p.getWaktu().format(FMT_JAM));
        timeLbl.getStyleClass().add("caption-micro");
        Label stBadge = UiComponents.createBadge(statusLabel, statusBadgeClass);
        foot.getChildren().addAll(timeLbl, UiComponents.createSpacer(), stBadge);

        card.getChildren().addAll(top, itemsWrap, foot);
        return card;
    }

    private static String shortId(String fullId) {
        if (fullId == null) return "#---";
        int idx = fullId.lastIndexOf('-');
        if (idx >= 0 && idx + 1 < fullId.length()) {
            return "#" + fullId.substring(idx + 1);
        }
        return fullId.length() > 10 ? "#" + fullId.substring(fullId.length() - 6) : fullId;
    }

    private static String summarizeItems(Pesanan p) {
        List<String> names = new ArrayList<>();
        for (ItemPesanan it : p.getItems()) {
            names.add(it.getProduk().getNama());
        }
        return names.isEmpty() ? "-" : String.join(", ", names);
    }
}
