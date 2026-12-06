package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Makanan;
import model.Minuman;
import model.Produk;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Halaman Kelola Menu & Stok Produk (Khusus Admin).
 * Terhubung langsung dengan ProdukRepository (tambah, edit, kontrol cepat stok +/-, hapus).
 */
public class KelolaMenuView extends BorderPane {

    private final Stage stage;
    private final AppContext ctx;

    private String searchQuery = "";
    private String selectedFilter = "Semua"; // Semua | Coffee | Non-Coffee | Pastry & Snack | Main Course | Dessert | Menipis
    private VBox tableRowsBox;
    private HBox filterBar;

    public KelolaMenuView(Stage stage, AppContext ctx, Consumer<String> onNavigate, Runnable onLogoutClick) {
        this.stage = stage;
        this.ctx = ctx;

        setTop(UiComponents.createGlobalHeader(ctx, "Kelola Menu", onNavigate, onLogoutClick));

        VBox body = new VBox(14);
        body.setPadding(new Insets(18, 24, 20, 24));
        body.setStyle("-fx-background-color: #F4F7FA;");

        // Page Header + Tombol "+ Tambah Produk Baru"
        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Kelola Menu & Stok Produk");
        title.getStyleClass().add("page-title");

        Button addBtn = new Button("+ Tambah Produk Baru");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> openProductModal(null));

        topRow.getChildren().addAll(title, UiComponents.createSpacer(), addBtn);

        // Search & Filter Bar
        filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("Cari produk berdasarkan nama atau kode SKU...");
        searchField.getStyleClass().add("input-surface");
        searchField.setPrefHeight(38);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n.trim().toLowerCase(Locale.ROOT);
            refreshTable();
        });

        HBox chipsWrap = new HBox(8);
        chipsWrap.setAlignment(Pos.CENTER_LEFT);
        filterBar.getChildren().addAll(searchField, chipsWrap);

        // Clean White Data Table Container
        VBox tableCard = new VBox(0);
        tableCard.getStyleClass().add("surface-card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        HBox headerRow = buildTableHeader();
        tableRowsBox = new VBox(0);
        ScrollPane tableScroll = new ScrollPane(tableRowsBox);
        tableScroll.setFitToWidth(true);
        VBox.setVgrow(tableScroll, Priority.ALWAYS);

        tableCard.getChildren().addAll(headerRow, tableScroll);
        body.getChildren().addAll(topRow, filterBar, tableCard);
        setCenter(body);

        rebuildFilterChips(chipsWrap);
        refreshTable();
    }

    private void rebuildFilterChips(HBox chipsWrap) {
        chipsWrap.getChildren().clear();
        List<Produk> all = ctx.getProdukRepository().findAll();
        long lowCount = all.stream().filter(p -> p.getStok() < 5).count();

        String[][] defs = {
                {"Semua", "Semua Kategori"},
                {"Coffee", "Coffee"},
                {"Non-Coffee", "Non-Coffee"},
                {"Pastry & Snack", "Pastry & Snack"},
                {"Main Course", "Main Course"},
                {"Menipis", "Stok Menipis (" + lowCount + ")"}
        };

        for (String[] d : defs) {
            Button chip = new Button(d[1]);
            chip.getStyleClass().add("filter-chip");
            if (d[0].equals(selectedFilter)) {
                chip.getStyleClass().add("filter-chip-active");
            } else if ("Menipis".equals(d[0])) {
                chip.getStyleClass().add("filter-chip-danger");
            }
            chip.setOnAction(e -> {
                selectedFilter = d[0];
                rebuildFilterChips(chipsWrap);
                refreshTable();
            });
            chipsWrap.getChildren().add(chip);
        }
    }

    private HBox buildTableHeader() {
        HBox row = new HBox(10);
        row.getStyleClass().add("table-header-row");
        row.setAlignment(Pos.CENTER_LEFT);

        row.getChildren().addAll(
                headerCell("PRODUK & SKU", 310),
                headerCell("KATEGORI", 150),
                headerCell("HARGA", 130),
                headerCell("KONTROL STOK CEPAT", 180),
                headerCell("STATUS", 150),
                headerCell("AKSI", 190)
        );
        return row;
    }

    private Label headerCell(String text, double width) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        l.setMinWidth(width);
        l.setPrefWidth(width);
        return l;
    }

    private void refreshTable() {
        tableRowsBox.getChildren().clear();
        List<Produk> all = ctx.getProdukRepository().findAll();
        List<Produk> filtered = new ArrayList<>();

        for (Produk p : all) {
            String mapped = UiComponents.mapCategoryGroup(p.getKategori());
            if ("Menipis".equals(selectedFilter)) {
                if (p.getStok() >= 5) continue;
            } else if (!"Semua".equals(selectedFilter) && !mapped.equals(selectedFilter)) {
                continue;
            }
            if (!searchQuery.isEmpty()) {
                boolean match = p.getNama().toLowerCase(Locale.ROOT).contains(searchQuery)
                        || p.getId().toLowerCase(Locale.ROOT).contains(searchQuery)
                        || p.getKategori().toLowerCase(Locale.ROOT).contains(searchQuery)
                        || mapped.toLowerCase(Locale.ROOT).contains(searchQuery);
                if (!match) continue;
            }
            filtered.add(p);
        }

        if (filtered.isEmpty()) {
            Label empty = new Label("Belum ada produk yang cocok dengan filter.");
            empty.getStyleClass().add("muted-text");
            empty.setPadding(new Insets(28, 20, 28, 20));
            tableRowsBox.getChildren().add(empty);
            return;
        }

        for (Produk p : filtered) {
            tableRowsBox.getChildren().add(buildProductRow(p));
        }
    }

    private HBox buildProductRow(Produk p) {
        int stok = p.getStok();
        boolean warn = stok < 5;

        HBox row = new HBox(10);
        row.getStyleClass().add(warn ? "table-data-row-warn" : "table-data-row");
        row.setAlignment(Pos.CENTER_LEFT);

        // Col 1: Produk & SKU
        VBox col1 = new VBox(2);
        col1.setMinWidth(310);
        col1.setPrefWidth(310);
        Label nm = new Label(p.getNama());
        nm.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label sku = new Label(p.getId() + " | " + (p instanceof Minuman ? "Minuman" : "Makanan"));
        sku.getStyleClass().add("caption-micro");
        col1.getChildren().addAll(nm, sku);

        // Col 2: Kategori
        Label col2 = new Label(UiComponents.mapCategoryGroup(p.getKategori()));
        col2.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");
        col2.setMinWidth(150);
        col2.setPrefWidth(150);

        // Col 3: Harga
        Label col3 = new Label(UiComponents.formatRupiah(p.getHargaDasar()));
        col3.getStyleClass().add("price-text");
        col3.setMinWidth(130);
        col3.setPrefWidth(130);

        // Col 4: Kontrol Stok Cepat (- / +)
        HBox col4Wrap = new HBox();
        col4Wrap.setMinWidth(180);
        col4Wrap.setPrefWidth(180);
        col4Wrap.setAlignment(Pos.CENTER_LEFT);

        HBox stepper = new HBox(10);
        stepper.getStyleClass().add("qty-box");
        stepper.setAlignment(Pos.CENTER);
        if (warn) {
            stepper.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #FCA5A5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 3 8;");
        }

        Button minBtn = new Button("−");
        minBtn.getStyleClass().add("qty-btn");
        minBtn.setDisable(stok <= 0);
        Label stLbl = new Label(String.valueOf(stok));
        stLbl.setStyle(warn
                ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #B91C1C; -fx-min-width: 24; -fx-alignment: center;"
                : "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-min-width: 24; -fx-alignment: center;");
        Button plsBtn = new Button("+");
        plsBtn.getStyleClass().add("qty-btn");

        minBtn.setOnAction(e -> {
            if (p.getStok() > 0) {
                p.setStok(p.getStok() - 1);
                ctx.getProdukRepository().save(p);
                refreshAllChipsAndTable();
            }
        });
        plsBtn.setOnAction(e -> {
            p.tambahStok(1);
            ctx.getProdukRepository().save(p);
            refreshAllChipsAndTable();
        });

        stepper.getChildren().addAll(minBtn, stLbl, plsBtn);
        col4Wrap.getChildren().add(stepper);

        // Col 5: Status
        HBox col5 = new HBox();
        col5.setMinWidth(150);
        col5.setPrefWidth(150);
        col5.setAlignment(Pos.CENTER_LEFT);
        Label badge = stok == 0
                ? UiComponents.createBadge("HABIS", "badge-neutral")
                : (stok < 5 ? UiComponents.createBadge("Menipis", "badge-danger")
                : UiComponents.createBadge("Stok Aman", "badge-success"));
        col5.getChildren().add(badge);

        // Col 6: Aksi (Edit & Hapus)
        HBox col6 = new HBox(8);
        col6.setMinWidth(190);
        col6.setPrefWidth(190);
        col6.setAlignment(Pos.CENTER_LEFT);

        Button editBtn = new Button("Edit");
        editBtn.setStyle("-fx-background-color: #F0F7FC; -fx-border-color: #D6DFE8; -fx-text-fill: #1A6BA4; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 7; -fx-border-radius: 7; -fx-padding: 6 12; -fx-cursor: hand;");
        editBtn.setOnAction(e -> openProductModal(p));

        Button delBtn = new Button("Hapus");
        delBtn.setStyle("-fx-background-color: #FEE2E2; -fx-border-color: #FCA5A5; -fx-text-fill: #B91C1C; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 7; -fx-border-radius: 7; -fx-padding: 6 12; -fx-cursor: hand;");
        delBtn.setOnAction(e -> confirmDelete(p));

        col6.getChildren().addAll(editBtn, delBtn);

        row.getChildren().addAll(col1, col2, col3, col4Wrap, col5, col6);
        return row;
    }

    private void refreshAllChipsAndTable() {
        if (filterBar.getChildren().size() > 1 && filterBar.getChildren().get(1) instanceof HBox chipsWrap) {
            rebuildFilterChips(chipsWrap);
        }
        refreshTable();
    }

    private void openProductModal(Produk existing) {
        boolean isEdit = existing != null;

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(stage);
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox card = new VBox(0);
        card.getStyleClass().add("modal-card");
        card.setPrefWidth(480);

        HBox hdr = new HBox(10);
        hdr.getStyleClass().add("modal-header");
        hdr.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label(isEdit ? "Edit Produk — " + existing.getId() : "Tambah Produk Baru");
        t.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Button cls = new Button("✕");
        cls.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6DFE8; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand;");
        cls.setOnAction(e -> dialog.close());
        hdr.getChildren().addAll(t, UiComponents.createSpacer(), cls);

        VBox body = new VBox(12);
        body.setPadding(new Insets(18, 22, 18, 22));

        TextField idField = new TextField(isEdit ? existing.getId() : suggestNextId());
        idField.getStyleClass().add("input-field");
        idField.setDisable(isEdit);

        TextField namaField = new TextField(isEdit ? existing.getNama() : "");
        namaField.setPromptText("Contoh: Caramel Macchiato");
        namaField.getStyleClass().add("input-field");

        ComboBox<String> jenisBox = new ComboBox<>();
        jenisBox.getItems().addAll("Minuman", "Makanan");
        jenisBox.setValue(isEdit ? (existing instanceof Minuman ? "Minuman" : "Makanan") : "Minuman");
        jenisBox.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> kategoriBox = new ComboBox<>();
        kategoriBox.getItems().addAll("Coffee", "Non-Coffee", "Pastry & Snack", "Main Course", "Dessert");
        kategoriBox.setValue(isEdit ? UiComponents.mapCategoryGroup(existing.getKategori()) : "Coffee");
        kategoriBox.setMaxWidth(Double.MAX_VALUE);

        TextField hargaField = new TextField(isEdit ? String.valueOf(Math.round(existing.getHargaDasar())) : "");
        hargaField.setPromptText("Contoh: 28000");
        hargaField.getStyleClass().add("input-field");

        TextField stokField = new TextField(isEdit ? String.valueOf(existing.getStok()) : "10");
        stokField.setPromptText("Contoh: 15");
        stokField.getStyleClass().add("input-field");

        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-text");
        errLbl.setVisible(false);
        errLbl.setManaged(false);
        errLbl.setWrapText(true);

        HBox row1 = new HBox(10, labeled("Kode SKU", idField), labeled("Jenis", jenisBox));
        HBox.setHgrow(row1.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row1.getChildren().get(1), Priority.ALWAYS);

        HBox row2 = new HBox(10, labeled("Harga Dasar (Rp)", hargaField), labeled("Stok Awal", stokField));
        HBox.setHgrow(row2.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(row2.getChildren().get(1), Priority.ALWAYS);

        body.getChildren().addAll(row1, labeled("Nama Produk", namaField), labeled("Kategori", kategoriBox), row2, errLbl);

        HBox foot = new HBox(10);
        foot.getStyleClass().add("modal-footer");
        foot.setAlignment(Pos.CENTER_RIGHT);
        Button cancel = new Button("Batal");
        cancel.getStyleClass().add("btn-outline");
        cancel.setOnAction(e -> dialog.close());
        Button save = new Button(isEdit ? "Simpan Perubahan" : "Tambah Produk");
        save.getStyleClass().add("btn-primary");

        save.setOnAction(e -> {
            try {
                String id = idField.getText().trim();
                String nama = namaField.getText().trim();
                String kat = kategoriBox.getValue();
                double harga = Double.parseDouble(hargaField.getText().trim());
                int stok = Integer.parseInt(stokField.getText().trim());
                String jenis = jenisBox.getValue();

                Produk produk = "Minuman".equals(jenis)
                        ? new Minuman(id, nama, harga, kat, stok)
                        : new Makanan(id, nama, harga, kat, stok);

                ctx.getProdukRepository().save(produk);
                dialog.close();
                refreshAllChipsAndTable();
            } catch (Exception ex) {
                errLbl.setText("Input tidak valid: " + ex.getMessage());
                errLbl.setVisible(true);
                errLbl.setManaged(true);
            }
        });
        foot.getChildren().addAll(cancel, save);

        card.getChildren().addAll(hdr, body, foot);
        StackPane backdrop = new StackPane(card);
        backdrop.setPadding(new Insets(24));
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.45);");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) dialog.close();
        });

        Scene sc = new Scene(backdrop, stage.getWidth(), stage.getHeight());
        sc.setFill(Color.TRANSPARENT);
        sc.getStylesheets().add(KelolaMenuView.class.getResource("/style.css").toExternalForm());
        dialog.setScene(sc);
        dialog.setX(stage.getX());
        dialog.setY(stage.getY());
        dialog.showAndWait();
    }

    private void confirmDelete(Produk p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle("Hapus Produk");
        alert.setHeaderText("Hapus \"" + p.getNama() + "\" (" + p.getId() + ")?");
        alert.setContentText("Produk akan dihapus dari data/menu.csv.");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                ctx.getProdukRepository().delete(p.getId());
                refreshAllChipsAndTable();
            }
        });
    }

    private String suggestNextId() {
        int next = ctx.getProdukRepository().findAll().size() + 1;
        return String.format("M%03d", next);
    }

    private static VBox labeled(String title, Control field) {
        VBox box = new VBox(4);
        Label l = new Label(title);
        l.getStyleClass().add("label-small");
        box.getChildren().addAll(l, field);
        return box;
    }
}
