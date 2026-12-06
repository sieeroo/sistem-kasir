package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Scene;

import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Komponen visual reusable Pure JavaFX sesuai identitas visual BIRU123 di Figma.
 */
public final class UiComponents {

    private static final NumberFormat RUPIAH_FMT;

    static {
        RUPIAH_FMT = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        RUPIAH_FMT.setMaximumFractionDigits(0);
    }

    private UiComponents() {}

    public static String formatRupiah(double amount) {
        return "Rp " + RUPIAH_FMT.format(Math.round(amount));
    }

    /**
     * Memetakan nama kategori di menu.csv (Bahasa Indonesia / Inggris)
     * ke 5 grup kategori utama pada UI Figma:
     * Coffee, Non-Coffee, Pastry & Snack, Main Course, Dessert.
     */
    public static String mapCategoryGroup(String rawCategory) {
        if (rawCategory == null || rawCategory.isBlank()) return "Pastry & Snack";
        String c = rawCategory.trim().toLowerCase(Locale.ROOT);
        if (c.contains("non-kopi") || c.contains("non kopi") || c.contains("non-coffee")
                || c.contains("non coffee") || c.contains("teh") || c.contains("tea")
                || c.contains("matcha") || c.contains("coklat") || c.contains("choco")) {
            return "Non-Coffee";
        }
        if (c.contains("kopi") || c.contains("coffee") || c.contains("espresso") || c.contains("latte")) {
            return "Coffee";
        }
        if (c.contains("dessert") || c.contains("cake") || c.contains("ice cream") || c.contains("pudding")) {
            return "Dessert";
        }
        if (c.contains("makanan berat") || c.contains("main") || c.contains("nasi") || c.contains("rice")) {
            return "Main Course";
        }
        if (c.contains("pastry") || c.contains("snack") || c.contains("roti") || c.contains("bakery")) {
            return "Pastry & Snack";
        }
        return "Pastry & Snack";
    }

    /**
     * Logo BIRU123: badge Ocean Blue dengan monogram B + wordmark bold.
     */
    public static HBox createBrandLogo(boolean large) {
        HBox box = new HBox(large ? 12 : 10);
        box.setAlignment(Pos.CENTER_LEFT);

        double badgeSize = large ? 44 : 36;
        StackPane badge = new StackPane();
        badge.getStyleClass().add("brand-badge");
        badge.setMinSize(badgeSize, badgeSize);
        badge.setPrefSize(badgeSize, badgeSize);
        badge.setMaxSize(badgeSize, badgeSize);

        Label mono = new Label("B");
        mono.setStyle(String.format(
                "-fx-text-fill: #FFFFFF; -fx-font-size: %.0fpx; -fx-font-weight: bold;",
                large ? 24.0 : 20.0
        ));
        badge.getChildren().add(mono);

        Label wordmark = new Label("BIRU123");
        wordmark.getStyleClass().add("brand-wordmark");
        if (large) {
            wordmark.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        }

        box.getChildren().addAll(badge, wordmark);
        return box;
    }

    /**
     * Aksen khas 3 garis miring Ocean Blue di kanan atas header.
     */
    public static Pane createDiagonalStripes(double height) {
        Pane pane = new Pane();
        pane.setMinSize(96, height);
        pane.setPrefSize(96, height);
        pane.setMaxSize(96, height);

        double[] offsets = {14, 35, 56};
        for (double x : offsets) {
            Polygon stripe = new Polygon(
                    x, height,
                    x + 34, 0,
                    x + 45, 0,
                    x + 11, height
            );
            stripe.setFill(Color.web("#3A79A6"));
            pane.getChildren().add(stripe);
        }
        return pane;
    }

    /**
     * Latar belakang ombak biru-putih khas BIRU123.
     * Memuat gambar transparan /wave-bg.png di src/resources/wave-bg.png,
     * dengan fallback otomatis ke ombak vektor jika file tidak ditemukan.
     */
    public static StackPane createOceanWaveBackdrop() {
        StackPane bg = new StackPane();
        bg.getStyleClass().add("ocean-backdrop");

        InputStream waveStream = UiComponents.class.getResourceAsStream("/wave-bg.png");
        if (waveStream != null) {
            Image waveImg = new Image(waveStream);
            ImageView waveView = new ImageView(waveImg);
            waveView.setPreserveRatio(true);
            waveView.setSmooth(true);
            waveView.setMouseTransparent(true);
            waveView.fitWidthProperty().bind(bg.widthProperty());
            StackPane.setAlignment(waveView, Pos.BOTTOM_CENTER);
            bg.getChildren().add(waveView);
            return bg;
        }

        Pane waveLayer = new Pane();
        waveLayer.setMouseTransparent(true);

        // Gelombang belakang (biru tua lembut)
        SVGPath waveBack = new SVGPath();
        waveBack.setContent(
                "M 0 540 C 180 430 340 610 540 520 C 760 420 960 590 1280 470 L 1280 860 L 0 860 Z"
        );
        waveBack.setFill(Color.web("#2B6590"));

        // Gelombang tengah (biru laut dalam)
        SVGPath waveMid = new SVGPath();
        waveMid.setContent(
                "M 0 600 C 210 500 420 690 660 580 C 900 470 1090 640 1280 540 L 1280 860 L 0 860 Z"
        );
        waveMid.setFill(Color.web("#1D517A"));

        // Aksen buih putih (seafoam)
        SVGPath foamLeft = new SVGPath();
        foamLeft.setContent(
                "M 0 650 C 160 570 310 700 500 635 C 670 575 820 705 1030 630 C 1140 590 1220 620 1280 605 L 1280 860 L 0 860 Z"
        );
        foamLeft.setFill(Color.web("#DCECF8", 0.30));

        SVGPath waveFront = new SVGPath();
        waveFront.setContent(
                "M 0 700 C 200 640 390 745 640 685 C 880 625 1080 735 1280 665 L 1280 860 L 0 860 Z"
        );
        waveFront.setFill(Color.web("#144267", 0.72));

        SVGPath crestHighlight = new SVGPath();
        crestHighlight.setContent(
                "M 0 652 C 160 572 310 702 500 637 C 670 577 820 707 1030 632 C 1140 592 1220 622 1280 607"
        );
        crestHighlight.setFill(Color.TRANSPARENT);
        crestHighlight.setStroke(Color.web("#FFFFFF", 0.65));
        crestHighlight.setStrokeWidth(3.0);

        waveLayer.getChildren().addAll(waveBack, waveMid, foamLeft, waveFront, crestHighlight);
        bg.getChildren().add(waveLayer);
        return bg;
    }

    /**
     * Header Global untuk semua halaman setelah login.
     * - Mode Kasir: Katalog, Antrian
     * - Mode Admin: Katalog, Antrian, Kelola Menu, Riwayat
     * - Jam & tanggal real-time via AppContext Timeline.
     */
    public static HBox createGlobalHeader(
            AppContext ctx,
            String activeTab,
            Consumer<String> onNavigate,
            Runnable onLogoutClick
    ) {
        HBox header = new HBox();
        header.getStyleClass().add("global-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(64);
        header.setMinHeight(64);
        header.setMaxHeight(64);

        HBox content = new HBox(18);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 12, 0, 20));
        HBox.setHgrow(content, Priority.ALWAYS);

        // 1. Brand Logo
        HBox logo = createBrandLogo(false);

        // 2. Navigasi Tengah (otomatis berdasarkan Role Kasir vs Admin)
        HBox nav = new HBox(6);
        nav.setAlignment(Pos.CENTER_LEFT);
        String[] tabs = ctx.isAdmin()
                ? new String[]{"Katalog", "Antrian", "Kelola Menu", "Riwayat"}
                : new String[]{"Katalog", "Antrian"};

        for (String tabName : tabs) {
            Button tabBtn = new Button(tabName);
            tabBtn.getStyleClass().add("nav-tab");
            if (tabName.equals(activeTab)) {
                tabBtn.getStyleClass().add("nav-tab-active");
            }
            tabBtn.setOnAction(e -> {
                if (!tabName.equals(activeTab)) {
                    onNavigate.accept(tabName);
                }
            });
            nav.getChildren().add(tabBtn);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // 3. Kanan: Tanggal & Jam real-time + User Badge + Tombol Keluar
        VBox clockBox = new VBox(0);
        clockBox.setAlignment(Pos.CENTER_RIGHT);
        Label dateLbl = new Label();
        dateLbl.getStyleClass().add("caption-micro");
        Label timeLbl = new Label();
        timeLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        clockBox.getChildren().addAll(dateLbl, timeLbl);

        ctx.addClockListener((now, timeStr) -> {
            dateLbl.setText(now.format(AppContext.FMT_TANGGAL_SINGKAT));
            timeLbl.setText(now.format(AppContext.FMT_JAM_DETIK) + " WIB");
        });

        HBox userBadge = new HBox(8);
        userBadge.getStyleClass().add("user-badge");
        userBadge.setAlignment(Pos.CENTER_LEFT);
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("user-avatar");
        String initial = ctx.getDisplayNameShort().isEmpty()
                ? "K"
                : ctx.getDisplayNameShort().substring(0, 1).toUpperCase(Locale.ROOT);
        Label initLbl = new Label(initial);
        initLbl.getStyleClass().add("user-avatar-text");
        avatar.getChildren().add(initLbl);

        Label userText = new Label(ctx.getDisplayNameShort() + " • " + ctx.getRoleLabel());
        userText.getStyleClass().add("user-badge-text");
        userBadge.getChildren().addAll(avatar, userText);

        Button logoutBtn = new Button("Keluar");
        logoutBtn.getStyleClass().add("btn-logout");
        logoutBtn.setOnAction(e -> onLogoutClick.run());

        content.getChildren().addAll(logo, nav, spacer, clockBox, userBadge, logoutBtn);

        // 4. Aksen 3 garis miring kanan atas
        Pane stripes = createDiagonalStripes(64);
        header.getChildren().addAll(content, stripes);
        return header;
    }

    /**
     * Header sederhana untuk Standby & Login.
     */
    public static HBox createAuthHeader(String statusText) {
        HBox header = new HBox();
        header.getStyleClass().add("global-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(64);
        header.setMinHeight(64);
        header.setMaxHeight(64);

        HBox left = new HBox(16);
        left.setAlignment(Pos.CENTER_LEFT);
        left.setPadding(new Insets(0, 16, 0, 28));
        HBox.setHgrow(left, Priority.ALWAYS);

        HBox logo = createBrandLogo(false);
        Label pill = new Label(statusText);
        pill.getStyleClass().add("badge-primary");

        left.getChildren().addAll(logo, pill);
        header.getChildren().addAll(left, createDiagonalStripes(64));
        return header;
    }

    /**
     * Pop-up konfirmasi Akhiri Shift / Logout.
     */
    public static void showLogoutDialog(Stage owner, AppContext ctx, Runnable onConfirmLogout) {
        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox card = new VBox(0);
        card.getStyleClass().add("modal-card");
        card.setPrefWidth(430);

        // Header
        HBox hdr = new HBox();
        hdr.getStyleClass().add("modal-header");
        hdr.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        Label title = new Label("Akhiri Shift Kasir?");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Label sub = new Label("Pastikan seluruh transaksi telah tersimpan dengan benar.");
        sub.getStyleClass().add("caption-micro");
        titleBox.getChildren().addAll(title, sub);
        hdr.getChildren().add(titleBox);

        // Body
        VBox body = new VBox(16);
        body.setPadding(new Insets(20, 22, 20, 22));

        VBox warn = new VBox(4);
        warn.getStyleClass().add("error-banner");
        Label wTitle = new Label("Akun aktif: " + ctx.getCurrentUser().getNamaLengkap() + " (" + ctx.getRoleLabel() + ")");
        wTitle.getStyleClass().add("error-text");
        Label wDesc = new Label("Anda akan keluar dari sesi saat ini dan kembali ke Monitor Standby.");
        wDesc.getStyleClass().add("caption-micro");
        wDesc.setWrapText(true);
        warn.getChildren().addAll(wTitle, wDesc);

        HBox actions = new HBox(12);
        Button cancelBtn = new Button("Batal");
        cancelBtn.getStyleClass().add("btn-outline");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cancelBtn, Priority.ALWAYS);
        cancelBtn.setOnAction(e -> dialog.close());

        Button confirmBtn = new Button("Ya, Akhiri Shift");
        confirmBtn.getStyleClass().add("btn-danger");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(confirmBtn, Priority.ALWAYS);
        confirmBtn.setOnAction(e -> {
            dialog.close();
            onConfirmLogout.run();
        });
        actions.getChildren().addAll(cancelBtn, confirmBtn);

        body.getChildren().addAll(warn, actions);
        card.getChildren().addAll(hdr, body);

        StackPane backdrop = new StackPane(card);
        backdrop.setPadding(new Insets(24));
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.45);");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) dialog.close();
        });

        Scene scene = new Scene(backdrop, owner.getWidth(), owner.getHeight());
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(UiComponents.class.getResource("/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.setX(owner.getX());
        dialog.setY(owner.getY());
        dialog.showAndWait();
    }

    /**
     * Helper badge teks bersih tanpa dot.
     */
    public static Label createBadge(String text, String styleClass) {
        Label l = new Label(text);
        l.getStyleClass().add(styleClass);
        return l;
    }

    public static Node createSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
