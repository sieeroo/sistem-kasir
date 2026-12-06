package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.ItemPesanan;
import model.Pesanan;
import model.Produk;
import model.StatusPesanan;

import java.util.*;
import java.util.function.Consumer;

/**
 * Halaman Utama Katalog Menu (3/4 Kiri) & Keranjang Full-Scroll (1/4 Kanan).
 * - TANPA foto/gambar produk pada kartu katalog (tipografi bersih, badge stok & harga).
 * - Penamaan kategori: Semua, Coffee, Non-Coffee, Pastry & Snack, Main Course, Dessert.
 * - Section Best Seller dinamis di bagian atas.
 * - Panel kanan 1/4 adalah 1 ScrollPane vertikal penuh (Subtotal, PB1, Total, tombol bayar ikut scroll).
 * - Produk sama dengan custom request berbeda dipisah menjadi baris terpisah.
 */
public class KatalogView extends BorderPane {

    private static final String[] CATEGORIES = {
            "Semua", "Coffee", "Non-Coffee", "Pastry & Snack", "Main Course", "Dessert"
    };

    private final Stage stage;
    private final AppContext ctx;
    private final Consumer<String> onNavigate;
    private final Consumer<Pesanan> onOrderCompleted;

    private String activeCategory = "Semua";
    private String activeQuickFilter = "Semua"; // Semua | Best Seller | Menipis
    private String searchQuery = "";

    private VBox sidebarBox;
    private VBox catalogSectionsBox;
    private VBox cartScrollContent;
    private Label liveBaristaSummaryLbl;
    private Runnable antrianListener;

    public KatalogView(
            Stage stage,
            AppContext ctx,
            Consumer<String> onNavigate,
            Consumer<Pesanan> onOrderCompleted,
            Runnable onLogoutClick
    ) {
        this.stage = stage;
        this.ctx = ctx;
        this.onNavigate = onNavigate;
        this.onOrderCompleted = onOrderCompleted;

        setTop(UiComponents.createGlobalHeader(ctx, "Katalog", onNavigate, onLogoutClick));

        // Split utama: 3/4 Kiri (75%) dan 1/4 Kanan (25%)
        GridPane mainGrid = new GridPane();
        ColumnConstraints colLeft = new ColumnConstraints();
        colLeft.setPercentWidth(75.0);
        colLeft.setHgrow(Priority.ALWAYS);
        ColumnConstraints colRight = new ColumnConstraints();
        colRight.setPercentWidth(25.0);
        colRight.setHgrow(Priority.ALWAYS);
        RowConstraints rowFull = new RowConstraints();
        rowFull.setPercentHeight(100.0);
        rowFull.setVgrow(Priority.ALWAYS);
        mainGrid.getColumnConstraints().addAll(colLeft, colRight);
        mainGrid.getRowConstraints().add(rowFull);

        BorderPane leftPanel = buildLeftCatalogPanel();
        ScrollPane rightCartScroll = buildRightFullScrollCart();

        mainGrid.add(leftPanel, 0, 0);
        mainGrid.add(rightCartScroll, 1, 0);
        setCenter(mainGrid);

        // Live listener untuk bar bawah LIVE BARISTA
        antrianListener = this::refreshLiveBaristaBar;
        ctx.addAntrianListener(antrianListener);

        refreshAll();
    }

    public void dispose() {
        if (antrianListener != null) {
            ctx.removeAntrianListener(antrianListener);
        }
    }

    private BorderPane buildLeftCatalogPanel() {
        BorderPane left = new BorderPane();
        left.setStyle("-fx-background-color: #F4F7FA;");

        // 1. Sidebar Kategori di kiri (176px)
        sidebarBox = new VBox(6);
        sidebarBox.getStyleClass().add("sidebar-panel");
        sidebarBox.setPrefWidth(176);
        sidebarBox.setMinWidth(176);
        sidebarBox.setPadding(new Insets(16, 10, 16, 10));
        left.setLeft(sidebarBox);

        // 2. Area Katalog (Search + Quick Filters + Scrollable Sections)
        VBox centerWrap = new VBox(0);
        centerWrap.setStyle("-fx-background-color: #F4F7FA;");

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(14, 18, 10, 18));

        TextField searchField = new TextField();
        searchField.setPromptText("Cari nama menu atau kategori...");
        searchField.getStyleClass().add("input-surface");
        searchField.setPrefHeight(38);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n.trim().toLowerCase(Locale.ROOT);
            refreshCatalogSections();
        });

        Button fAll = new Button("Semua");
        Button fBest = new Button("Best Seller");
        Button fLow = new Button("Menipis");

        Runnable syncFilterBtns = () -> {
            styleFilterChip(fAll, "Semua".equals(activeQuickFilter), false);
            styleFilterChip(fBest, "Best Seller".equals(activeQuickFilter), false);
            styleFilterChip(fLow, "Menipis".equals(activeQuickFilter), true);
        };
        fAll.setOnAction(e -> { activeQuickFilter = "Semua"; syncFilterBtns.run(); refreshCatalogSections(); });
        fBest.setOnAction(e -> { activeQuickFilter = "Best Seller"; syncFilterBtns.run(); refreshCatalogSections(); });
        fLow.setOnAction(e -> { activeQuickFilter = "Menipis"; syncFilterBtns.run(); refreshCatalogSections(); });
        syncFilterBtns.run();

        toolbar.getChildren().addAll(searchField, fAll, fBest, fLow);

        catalogSectionsBox = new VBox(18);
        catalogSectionsBox.setPadding(new Insets(4, 18, 22, 18));

        ScrollPane catalogScroll = new ScrollPane(catalogSectionsBox);
        catalogScroll.setFitToWidth(true);
        VBox.setVgrow(catalogScroll, Priority.ALWAYS);

        centerWrap.getChildren().addAll(toolbar, catalogScroll);
        left.setCenter(centerWrap);

        // 3. Bar Tipis Bawah (LIVE BARISTA + Lihat Antrian)
        HBox liveBar = new HBox(12);
        liveBar.getStyleClass().add("live-barista-bar");
        liveBar.setAlignment(Pos.CENTER_LEFT);
        liveBar.setPrefHeight(42);
        liveBar.setMinHeight(42);

        Label liveBadge = new Label("LIVE BARISTA");
        liveBadge.setStyle("-fx-background-color: rgba(22,163,74,0.22); -fx-text-fill: #86EFAC; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 99;");

        liveBaristaSummaryLbl = new Label("Barista siap menerima pesanan");
        liveBaristaSummaryLbl.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 11px;");

        Button lihatAntrianBtn = new Button("Lihat Antrian →");
        lihatAntrianBtn.getStyleClass().add("btn-live-link");
        lihatAntrianBtn.setOnAction(e -> onNavigate.accept("Antrian"));

        liveBar.getChildren().addAll(liveBadge, liveBaristaSummaryLbl, UiComponents.createSpacer(), lihatAntrianBtn);
        left.setBottom(liveBar);

        return left;
    }

    /**
     * Panel Kanan 1/4 = SATU kontainer ScrollPane vertikal penuh.
     */
    private ScrollPane buildRightFullScrollCart() {
        cartScrollContent = new VBox(14);
        cartScrollContent.setPadding(new Insets(16, 14, 24, 14));
        cartScrollContent.setStyle("-fx-background-color: #FFFFFF;");

        ScrollPane cartScroll = new ScrollPane(cartScrollContent);
        cartScroll.getStyleClass().add("cart-panel");
        cartScroll.setFitToWidth(true);
        cartScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return cartScroll;
    }

    public void refreshAll() {
        refreshSidebar();
        refreshCatalogSections();
        refreshCartPanel();
        refreshLiveBaristaBar();
    }

    private void refreshSidebar() {
        sidebarBox.getChildren().clear();
        List<Produk> allProduk = ctx.getProdukRepository().findAll();

        Label header = new Label("KATEGORI MENU");
        header.getStyleClass().add("caption-micro");
        header.setStyle("-fx-font-weight: bold; -fx-padding: 0 0 4 6;");
        sidebarBox.getChildren().add(header);

        for (String cat : CATEGORIES) {
            long count = "Semua".equals(cat)
                    ? allProduk.size()
                    : allProduk.stream().filter(p -> UiComponents.mapCategoryGroup(p.getKategori()).equals(cat)).count();

            HBox btnContent = new HBox(6);
            btnContent.setAlignment(Pos.CENTER_LEFT);
            Label nameLbl = new Label(cat);
            nameLbl.setStyle(cat.equals(activeCategory)
                    ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;"
                    : "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");

            Label cntLbl = new Label(String.valueOf(count));
            cntLbl.setStyle(cat.equals(activeCategory)
                    ? "-fx-background-color: #FFFFFF; -fx-text-fill: #1A6BA4; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 99;"
                    : "-fx-background-color: #E8EDF1; -fx-text-fill: #64748B; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 7; -fx-background-radius: 99;");

            btnContent.getChildren().addAll(nameLbl, UiComponents.createSpacer(), cntLbl);

            Button catBtn = new Button();
            catBtn.setGraphic(btnContent);
            catBtn.setMaxWidth(Double.MAX_VALUE);
            catBtn.getStyleClass().add("cat-btn");
            if (cat.equals(activeCategory)) {
                catBtn.getStyleClass().add("cat-btn-active");
            }
            catBtn.setOnAction(e -> {
                activeCategory = cat;
                refreshSidebar();
                refreshCatalogSections();
            });
            sidebarBox.getChildren().add(catBtn);
        }
    }

    private void refreshCatalogSections() {
        catalogSectionsBox.getChildren().clear();
        List<Produk> allProduk = ctx.getProdukRepository().findAll();
        List<Produk> bestSellers = ctx.getBestSellers(allProduk, 3);
        Set<String> bestSellerIds = new HashSet<>();
        for (Produk p : bestSellers) bestSellerIds.add(p.getId());

        // Filter produk berdasarkan kategori, search, & quick filter
        List<Produk> filtered = new ArrayList<>();
        for (Produk p : allProduk) {
            String mappedCat = UiComponents.mapCategoryGroup(p.getKategori());
            if (!"Semua".equals(activeCategory) && !mappedCat.equals(activeCategory)) continue;

            if (!searchQuery.isEmpty()) {
                boolean match = p.getNama().toLowerCase(Locale.ROOT).contains(searchQuery)
                        || p.getKategori().toLowerCase(Locale.ROOT).contains(searchQuery)
                        || mappedCat.toLowerCase(Locale.ROOT).contains(searchQuery)
                        || p.getId().toLowerCase(Locale.ROOT).contains(searchQuery);
                if (!match) continue;
            }

            if ("Best Seller".equals(activeQuickFilter) && !bestSellerIds.contains(p.getId())) continue;
            if ("Menipis".equals(activeQuickFilter) && !(p.getStok() > 0 && p.getStok() < 5)) continue;

            filtered.add(p);
        }

        if (filtered.isEmpty()) {
            VBox empty = new VBox(6);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(48, 20, 48, 20));
            Label t = new Label("Menu tidak ditemukan");
            t.getStyleClass().add("section-title");
            Label s = new Label("Coba ubah kata kunci pencarian atau pilih kategori lain.");
            s.getStyleClass().add("muted-text");
            empty.getChildren().addAll(t, s);
            catalogSectionsBox.getChildren().add(empty);
            return;
        }

        // Section 1: Best Seller dinamis (tampil di atas saat mode Semua & tidak sedang mencari/filter menipis)
        if ("Semua".equals(activeCategory) && searchQuery.isEmpty() && !"Menipis".equals(activeQuickFilter)) {
            catalogSectionsBox.getChildren().add(buildMenuSection("★ Best Seller", bestSellers, bestSellerIds));
        }

        // Section per kategori
        String[] displayGroups = {"Coffee", "Non-Coffee", "Pastry & Snack", "Main Course", "Dessert"};
        for (String group : displayGroups) {
            List<Produk> inGroup = new ArrayList<>();
            for (Produk p : filtered) {
                if (UiComponents.mapCategoryGroup(p.getKategori()).equals(group)) {
                    inGroup.add(p);
                }
            }
            if (!inGroup.isEmpty()) {
                catalogSectionsBox.getChildren().add(buildMenuSection(group, inGroup, bestSellerIds));
            }
        }
    }

    private VBox buildMenuSection(String title, List<Produk> produkList, Set<String> bestSellerIds) {
        VBox section = new VBox(10);
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        for (int c = 0; c < 3; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.333);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
        }

        for (int i = 0; i < produkList.size(); i++) {
            VBox card = buildMenuCard(produkList.get(i), bestSellerIds.contains(produkList.get(i).getId()));
            grid.add(card, i % 3, i / 3);
        }

        section.getChildren().addAll(titleLbl, grid);
        return section;
    }

    /**
     * Kartu Menu Katalog TANPA foto/gambar produk — fokus tipografi bersih, badge stok, dan tombol tambah.
     */
    private VBox buildMenuCard(Produk produk, boolean isBestSeller) {
        int stok = produk.getStok();
        boolean isOut = stok <= 0;
        boolean isLow = stok > 0 && stok < 5;

        VBox card = new VBox(10);
        card.getStyleClass().add("menu-card");
        if (isOut) {
            card.getStyleClass().add("menu-card-out");
        } else if (isLow) {
            card.getStyleClass().add("menu-card-low");
        }
        card.setMaxWidth(Double.MAX_VALUE);

        // Top row: Kategori tag + Status Badge
        HBox topRow = new HBox(6);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label catLbl = new Label(UiComponents.mapCategoryGroup(produk.getKategori()));
        catLbl.getStyleClass().add("caption-micro");
        catLbl.setStyle("-fx-font-weight: bold;");

        Label statusBadge;
        if (isOut) {
            statusBadge = UiComponents.createBadge("HABIS", "badge-neutral");
        } else if (isLow) {
            statusBadge = UiComponents.createBadge("Menipis", "badge-danger");
        } else if (isBestSeller) {
            statusBadge = UiComponents.createBadge("Best Seller", "badge-primary");
        } else {
            statusBadge = UiComponents.createBadge("Tersedia", "badge-success");
        }

        topRow.getChildren().addAll(catLbl, UiComponents.createSpacer(), statusBadge);

        // Nama Menu & ID
        VBox titleArea = new VBox(2);
        Label nameLbl = new Label(produk.getNama());
        nameLbl.getStyleClass().add("card-title");
        nameLbl.setWrapText(true);
        nameLbl.setMinHeight(36);
        Label idLbl = new Label(produk.getId() + " • " + (produk instanceof model.Minuman ? "Minuman" : "Makanan"));
        idLbl.getStyleClass().add("caption-micro");
        titleArea.getChildren().addAll(nameLbl, idLbl);

        // Footer: Harga + Stok di kiri, tombol (+) di kanan
        HBox foot = new HBox(8);
        foot.setAlignment(Pos.BOTTOM_LEFT);

        VBox priceCol = new VBox(2);
        Label priceLbl = new Label(UiComponents.formatRupiah(produk.getHargaDasar()));
        priceLbl.getStyleClass().add("price-text");
        if (isOut) {
            priceLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #94A3B8;");
        }

        Label stockLbl = new Label(isOut ? "Stok: 0" : (isLow ? "Sisa " + stok : "Stok: " + stok));
        stockLbl.setStyle(isLow
                ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;"
                : "-fx-font-size: 11px; -fx-text-fill: #64748B;");
        priceCol.getChildren().addAll(priceLbl, stockLbl);

        Button addBtn = new Button("+");
        addBtn.getStyleClass().add("btn-add-mini");
        addBtn.setDisable(isOut);

        Runnable openRequestModal = () -> {
            if (isOut) return;
            int inCart = countProductQtyInCart(produk.getId());
            if (inCart >= produk.getStok()) return;

            RequestMenuDialog.show(stage, produk, inCart).ifPresent(item -> {
                addItemToCartSeparatingCustom(item);
                refreshCartPanel();
            });
        };

        addBtn.setOnAction(e -> {
            e.consume();
            openRequestModal.run();
        });
        if (!isOut) {
            card.setOnMouseClicked(e -> openRequestModal.run());
        }

        foot.getChildren().addAll(priceCol, UiComponents.createSpacer(), addBtn);
        card.getChildren().addAll(topRow, titleArea, foot);
        return card;
    }

    /**
     * Aturan Keranjang: Produk sama dengan custom request berbeda (varian atau catatan)
     * WAJIB dipisah jadi baris tersendiri, hanya digabung jika produk + varian + catatan persis sama.
     */
    private void addItemToCartSeparatingCustom(ItemPesanan newItem) {
        List<ItemPesanan> cart = ctx.getKeranjang();
        for (int i = 0; i < cart.size(); i++) {
            ItemPesanan existing = cart.get(i);
            boolean sameProduct = existing.getProduk().getId().equals(newItem.getProduk().getId());
            boolean sameVarian = existing.getVarian().equalsIgnoreCase(newItem.getVarian());
            boolean sameCatatan = Objects.equals(
                    existing.getCatatan() == null ? "" : existing.getCatatan().trim(),
                    newItem.getCatatan() == null ? "" : newItem.getCatatan().trim()
            );
            if (sameProduct && sameVarian && sameCatatan) {
                int mergedQty = existing.getJumlah() + newItem.getJumlah();
                cart.set(i, new ItemPesanan(existing.getProduk(), existing.getVarian(), mergedQty, existing.getCatatan()));
                return;
            }
        }
        cart.add(newItem);
    }

    private int countProductQtyInCart(String productId) {
        int sum = 0;
        for (ItemPesanan it : ctx.getKeranjang()) {
            if (it.getProduk().getId().equals(productId)) {
                sum += it.getJumlah();
            }
        }
        return sum;
    }

    private void refreshCartPanel() {
        cartScrollContent.getChildren().clear();
        List<ItemPesanan> cart = ctx.getKeranjang();

        // 1. Header Keranjang
        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Keranjang");
        title.getStyleClass().add("section-title");
        Label countPill = UiComponents.createBadge(cart.size() + " baris", "badge-primary");

        Button clearBtn = new Button("Clear Cart");
        clearBtn.getStyleClass().add("btn-ghost-danger");
        clearBtn.setDisable(cart.isEmpty());
        clearBtn.setOnAction(e -> {
            ctx.clearKeranjang();
            refreshCartPanel();
        });
        head.getChildren().addAll(title, countPill, UiComponents.createSpacer(), clearBtn);
        cartScrollContent.getChildren().add(head);

        // 2. Input Nama Customer
        VBox custBox = new VBox(5);
        Label custLbl = new Label("Nama Customer");
        custLbl.getStyleClass().add("label-small");
        TextField custField = new TextField(ctx.getDraftNamaCustomer());
        custField.setPromptText("Masukkan nama customer...");
        custField.getStyleClass().add("input-field");
        custField.setPrefHeight(38);
        custField.textProperty().addListener((obs, o, n) -> ctx.setDraftNamaCustomer(n));
        custBox.getChildren().addAll(custLbl, custField);
        cartScrollContent.getChildren().add(custBox);

        // 3. Daftar Produk di Keranjang ATAU Empty State
        if (cart.isEmpty()) {
            VBox emptyBox = new VBox(8);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(36, 16, 36, 16));
            emptyBox.setStyle("-fx-background-color: #F4F7FA; -fx-border-color: #D6DFE8; -fx-border-radius: 12; -fx-background-radius: 12;");
            Label emptyTitle = new Label("Keranjang Kosong");
            emptyTitle.getStyleClass().add("card-title");
            Label emptySub = new Label("Klik kartu menu di sebelah kiri untuk mulai menambahkan pesanan.");
            emptySub.getStyleClass().add("caption-micro");
            emptySub.setStyle("-fx-text-alignment: center;");
            emptySub.setWrapText(true);
            emptyBox.getChildren().addAll(emptyTitle, emptySub);
            cartScrollContent.getChildren().add(emptyBox);
        } else {
            Label listLbl = new Label("Pesanan (" + cart.size() + " Item)");
            listLbl.getStyleClass().add("label-small");
            cartScrollContent.getChildren().add(listLbl);

            for (int i = 0; i < cart.size(); i++) {
                final int idx = i;
                ItemPesanan item = cart.get(i);
                cartScrollContent.getChildren().add(buildCartItemRow(item, idx));
            }
        }

        // 4. Toggle Dine In / Takeaway
        VBox tipeBox = new VBox(5);
        Label tipeLbl = new Label("Tipe Pesanan");
        tipeLbl.getStyleClass().add("label-small");

        HBox toggleWrap = new HBox(4);
        toggleWrap.getStyleClass().add("toggle-wrap");

        Button dineBtn = new Button("Dine In");
        dineBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(dineBtn, Priority.ALWAYS);
        dineBtn.getStyleClass().add("toggle-pill");
        if ("Dine In".equals(ctx.getDraftTipePesanan())) dineBtn.getStyleClass().add("toggle-pill-active");

        Button takeBtn = new Button("Takeaway");
        takeBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(takeBtn, Priority.ALWAYS);
        takeBtn.getStyleClass().add("toggle-pill");
        if ("Takeaway".equals(ctx.getDraftTipePesanan())) takeBtn.getStyleClass().add("toggle-pill-active");

        dineBtn.setOnAction(e -> { ctx.setDraftTipePesanan("Dine In"); refreshCartPanel(); });
        takeBtn.setOnAction(e -> { ctx.setDraftTipePesanan("Takeaway"); refreshCartPanel(); });
        toggleWrap.getChildren().addAll(dineBtn, takeBtn);
        tipeBox.getChildren().addAll(tipeLbl, toggleWrap);
        cartScrollContent.getChildren().add(tipeBox);

        // 5. Subtotal, Tax (PB1 10%), Total
        double subtotal = 0.0;
        for (ItemPesanan it : cart) subtotal += it.getSubtotal();
        double pb1 = Math.round(subtotal * 0.10 * 100.0) / 100.0;
        double total = Math.round((subtotal + pb1) * 100.0) / 100.0;

        VBox sumBox = new VBox(7);
        sumBox.getStyleClass().add("summary-box");
        sumBox.getChildren().addAll(
                createSumLine("Subtotal", UiComponents.formatRupiah(subtotal), false),
                createSumLine("Tax (PB1 10%)", UiComponents.formatRupiah(pb1), false),
                createSumLine("Total Bayar", UiComponents.formatRupiah(total), true)
        );
        cartScrollContent.getChildren().add(sumBox);

        // 6. Tombol Utama "Proses Order & Bayar"
        Button payBtn = new Button("Proses Order & Bayar");
        payBtn.getStyleClass().add("btn-primary");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setPrefHeight(44);
        payBtn.setDisable(cart.isEmpty());
        payBtn.setOnAction(e -> PaymentDialog.show(stage, ctx).ifPresent(pesanan -> {
            ctx.clearKeranjang();
            onOrderCompleted.accept(pesanan);
        }));
        cartScrollContent.getChildren().add(payBtn);
    }

    private VBox buildCartItemRow(ItemPesanan item, int index) {
        VBox row = new VBox(6);
        row.getStyleClass().add("cart-item-card");

        HBox top = new HBox(6);
        top.setAlignment(Pos.CENTER_LEFT);
        Label nameLbl = new Label(item.getProduk().getNama());
        nameLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        nameLbl.setWrapText(true);

        Button delBtn = new Button("✕");
        delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 2 4;");
        delBtn.setOnAction(e -> {
            ctx.getKeranjang().remove(index);
            refreshCartPanel();
        });
        top.getChildren().addAll(nameLbl, UiComponents.createSpacer(), delBtn);

        String metaText = item.getVarian();
        if (item.getCatatan() != null && !item.getCatatan().isBlank()) {
            metaText += " | " + item.getCatatan();
        }
        Label customLbl = new Label(metaText);
        customLbl.getStyleClass().add("caption-micro");
        customLbl.setWrapText(true);

        HBox bot = new HBox(6);
        bot.setAlignment(Pos.CENTER_LEFT);
        Label priceLbl = new Label(UiComponents.formatRupiah(item.getSubtotal()));
        priceLbl.getStyleClass().add("price-text");

        HBox qtyBox = new HBox(4);
        qtyBox.getStyleClass().add("qty-box");
        qtyBox.setAlignment(Pos.CENTER);

        Button minBtn = new Button("−");
        minBtn.getStyleClass().add("qty-btn");
        Label qLbl = new Label(String.valueOf(item.getJumlah()));
        qLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-min-width: 18; -fx-alignment: center;");
        Button plsBtn = new Button("+");
        plsBtn.getStyleClass().add("qty-btn");

        minBtn.setOnAction(e -> {
            if (item.getJumlah() <= 1) {
                ctx.getKeranjang().remove(index);
            } else {
                ctx.getKeranjang().set(index, new ItemPesanan(
                        item.getProduk(), item.getVarian(), item.getJumlah() - 1, item.getCatatan()));
            }
            refreshCartPanel();
        });
        plsBtn.setOnAction(e -> {
            int inCart = countProductQtyInCart(item.getProduk().getId());
            if (inCart < item.getProduk().getStok()) {
                ctx.getKeranjang().set(index, new ItemPesanan(
                        item.getProduk(), item.getVarian(), item.getJumlah() + 1, item.getCatatan()));
                refreshCartPanel();
            }
        });

        qtyBox.getChildren().addAll(minBtn, qLbl, plsBtn);
        bot.getChildren().addAll(priceLbl, UiComponents.createSpacer(), qtyBox);

        row.getChildren().addAll(top, customLbl, bot);
        return row;
    }

    private void refreshLiveBaristaBar() {
        List<Pesanan> list = ctx.getAntrianService().getDaftarAntrianAktif();
        long wait = list.stream().filter(p -> p.getStatus() == StatusPesanan.MENUNGGU).count();
        long proc = list.stream().filter(p -> p.getStatus() == StatusPesanan.DIPROSES).count();
        long done = list.stream().filter(p -> p.getStatus() == StatusPesanan.SELESAI).count();

        if (list.isEmpty()) {
            liveBaristaSummaryLbl.setText("Barista 1 & Barista 2 siap menerima pesanan baru");
        } else {
            liveBaristaSummaryLbl.setText(String.format(
                    "%d Menunggu  |  %d Sedang Diproses Barista  |  %d Selesai",
                    wait, proc, done
            ));
        }
    }

    private static HBox createSumLine(String label, String val, boolean bold) {
        HBox r = new HBox(6);
        r.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.setStyle(bold
                ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;"
                : "-fx-font-size: 12px; -fx-text-fill: #475569;");
        Label v = new Label(val);
        v.setStyle(bold
                ? "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;"
                : "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        r.getChildren().addAll(l, UiComponents.createSpacer(), v);
        return r;
    }

    private static void styleFilterChip(Button b, boolean active, boolean dangerTone) {
        b.getStyleClass().removeAll("filter-chip", "filter-chip-active", "filter-chip-danger");
        b.getStyleClass().add("filter-chip");
        if (active) {
            b.getStyleClass().add("filter-chip-active");
        } else if (dangerTone) {
            b.getStyleClass().add("filter-chip-danger");
        }
    }
}
