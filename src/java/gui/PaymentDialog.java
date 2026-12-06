package gui;

import discount.Diskon;
import discount.DiskonMember;
import discount.TanpaDiskon;
import exception.DataTidakValidException;
import exception.StokHabisException;
import exception.UangKurangException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.ItemPesanan;
import model.Pesanan;
import payment.Pembayaran;
import payment.Qris;
import payment.Tunai;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Modal Konfirmasi Order & Pembayaran sesuai desain Figma yang telah dirapikan.
 * - Menggunakan DiskonMember (10%) / TanpaDiskon dari package discount.
 * - Menggunakan Tunai / Qris dari package payment + adapter Debit implementing Pembayaran (tanpa ubah backend).
 * - Rumus perhitungan identik dengan KasirService: total = subtotal + pb1 (10% subtotal) - diskon.
 */
public final class PaymentDialog {

    private PaymentDialog() {}

    public static Optional<Pesanan> show(Stage owner, AppContext ctx) {
        List<ItemPesanan> items = new ArrayList<>(ctx.getKeranjang());
        if (items.isEmpty()) return Optional.empty();

        double subtotal = 0.0;
        for (ItemPesanan it : items) subtotal += it.getSubtotal();
        final double finalSubtotal = Math.round(subtotal * 100.0) / 100.0;
        final double finalPb1 = Math.round((finalSubtotal * 0.10) * 100.0) / 100.0;

        AtomicReference<Pesanan> resultRef = new AtomicReference<>(null);
        AtomicReference<Diskon> activeDiskon = new AtomicReference<>(new TanpaDiskon());
        AtomicReference<String> activeMethod = new AtomicReference<>("Cash");

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox card = new VBox(0);
        card.getStyleClass().add("modal-card");
        card.setPrefWidth(840);
        card.setMaxWidth(840);
        card.setMaxHeight(610);

        String custDisplay = ctx.getDraftNamaCustomer().isBlank() ? "Pelanggan" : ctx.getDraftNamaCustomer().trim();

        // Header
        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleStack = new VBox(2);
        Label title = new Label("Konfirmasi Order & Pembayaran");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Label sub = new Label("Customer: " + custDisplay + " | " + ctx.getDraftTipePesanan()
                + " | Kasir: " + ctx.getDisplayNameShort());
        sub.getStyleClass().add("caption-micro");
        titleStack.getChildren().addAll(title, sub);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6DFE8; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-font-weight: bold; -fx-text-fill: #475569;");
        closeBtn.setMinSize(32, 32);
        closeBtn.setOnAction(e -> dialog.close());
        header.getChildren().addAll(titleStack, UiComponents.createSpacer(), closeBtn);

        // Two-Column Body
        HBox cols = new HBox(22);
        cols.setPadding(new Insets(20, 22, 22, 22));

        // ==================== LEFT COLUMN: ITEM SUMMARY + MEMBER + TOTAL ====================
        VBox leftCol = new VBox(12);
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        VBox itemsBox = new VBox(8);
        itemsBox.setPadding(new Insets(12));
        itemsBox.setStyle("-fx-background-color: #F4F7FA; -fx-border-color: #D6DFE8; -fx-border-radius: 12; -fx-background-radius: 12;");
        for (ItemPesanan it : items) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.TOP_LEFT);
            VBox detail = new VBox(1);
            Label nm = new Label(it.getJumlah() + "x " + it.getProduk().getNama() + " (" + it.getVarian() + ")");
            nm.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
            detail.getChildren().add(nm);
            if (it.getCatatan() != null && !it.getCatatan().isBlank()) {
                Label note = new Label(it.getCatatan());
                note.getStyleClass().add("caption-micro");
                note.setWrapText(true);
                detail.getChildren().add(note);
            }
            Label pr = new Label(UiComponents.formatRupiah(it.getSubtotal()));
            pr.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
            row.getChildren().addAll(detail, UiComponents.createSpacer(), pr);
            itemsBox.getChildren().add(row);
        }

        ScrollPane itemsScroll = new ScrollPane(itemsBox);
        itemsScroll.setFitToWidth(true);
        itemsScroll.setPrefHeight(185);
        itemsScroll.setMaxHeight(200);

        // Kode Member (DiskonMember 10%)
        HBox memberRow = new HBox(8);
        memberRow.setAlignment(Pos.CENTER_LEFT);
        TextField memberField = new TextField();
        memberField.setPromptText("Kode Member (misal: BIRU-VIP10)");
        memberField.getStyleClass().add("input-surface");
        memberField.setPrefHeight(38);
        HBox.setHgrow(memberField, Priority.ALWAYS);

        Button applyMemberBtn = new Button("Terapkan");
        applyMemberBtn.getStyleClass().add("btn-secondary");
        applyMemberBtn.setPrefHeight(38);
        memberRow.getChildren().addAll(memberField, applyMemberBtn);

        Label memberStatusLbl = new Label();
        memberStatusLbl.setVisible(false);
        memberStatusLbl.setManaged(false);
        memberStatusLbl.setMaxWidth(Double.MAX_VALUE);

        // Totals Summary Box
        VBox totalsBox = new VBox(7);
        totalsBox.getStyleClass().add("summary-box");

        Label subValLbl = new Label(UiComponents.formatRupiah(finalSubtotal));
        subValLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label discValLbl = new Label("Rp 0");
        discValLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #15803D;");
        Label pb1ValLbl = new Label(UiComponents.formatRupiah(finalPb1));
        pb1ValLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label grandTotalLbl = new Label();
        grandTotalLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");

        totalsBox.getChildren().addAll(
                createLine("Subtotal (" + items.size() + " baris)", subValLbl, false),
                createLine("Diskon Member (10%)", discValLbl, false),
                createLine("Tax (PB1 10%)", pb1ValLbl, false),
                createLine("Grand Total", grandTotalLbl, true)
        );

        leftCol.getChildren().addAll(itemsScroll, memberRow, memberStatusLbl, totalsBox);

        // ==================== RIGHT COLUMN: METODE PEMBAYARAN ====================
        VBox rightCol = new VBox(14);
        rightCol.setPrefWidth(360);
        rightCol.setMinWidth(360);

        Label methTitle = new Label("METODE PEMBAYARAN");
        methTitle.getStyleClass().add("caption-micro");
        methTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748B;");

        HBox methodTabs = new HBox(8);
        Button cashTab = new Button("Cash");
        Button qrisTab = new Button("QRIS");
        Button debitTab = new Button("DEBIT");
        for (Button b : new Button[]{cashTab, qrisTab, debitTab}) {
            b.setMaxWidth(Double.MAX_VALUE);
            b.setPrefHeight(40);
            HBox.setHgrow(b, Priority.ALWAYS);
        }
        methodTabs.getChildren().addAll(cashTab, qrisTab, debitTab);

        // Cash input section
        VBox cashSection = new VBox(8);
        cashSection.setPadding(new Insets(14));
        cashSection.setStyle("-fx-background-color: #F4F7FA; -fx-border-color: #D6DFE8; -fx-border-radius: 12; -fx-background-radius: 12;");
        Label cashLbl = new Label("Uang Diterima");
        cashLbl.getStyleClass().add("label-small");

        HBox nominalWrap = new HBox(8);
        nominalWrap.setAlignment(Pos.CENTER_LEFT);
        nominalWrap.setPadding(new Insets(4, 12, 4, 12));
        nominalWrap.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #398ECA; -fx-border-width: 1.8; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label rpPrefix = new Label("Rp");
        rpPrefix.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        TextField cashField = new TextField();
        cashField.setPromptText("0");
        cashField.setStyle("-fx-background-color: transparent; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-alignment: center-right;");
        HBox.setHgrow(cashField, Priority.ALWAYS);
        nominalWrap.getChildren().addAll(rpPrefix, cashField);
        cashSection.getChildren().addAll(cashLbl, nominalWrap);

        // Non-cash info box (QRIS / DEBIT)
        VBox nonCashInfo = new VBox(4);
        nonCashInfo.setPadding(new Insets(14));
        nonCashInfo.setStyle("-fx-background-color: #F0F7FC; -fx-border-color: #D6DFE8; -fx-border-radius: 12; -fx-background-radius: 12;");
        Label nonCashTitle = new Label("Pembayaran Non-Tunai (Nominal Pas)");
        nonCashTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Label nonCashSub = new Label("Nominal ditagihkan sesuai Grand Total tanpa kembalian.");
        nonCashSub.getStyleClass().add("caption-micro");
        nonCashSub.setWrapText(true);
        nonCashInfo.getChildren().addAll(nonCashTitle, nonCashSub);
        nonCashInfo.setVisible(false);
        nonCashInfo.setManaged(false);

        // Kembalian Box
        HBox changeBox = new HBox(8);
        changeBox.getStyleClass().add("change-box");
        changeBox.setAlignment(Pos.CENTER_LEFT);
        Label changeTitle = new Label("Kembalian");
        changeTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
        Label changeValLbl = new Label("Rp 0");
        changeValLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
        changeBox.getChildren().addAll(changeTitle, UiComponents.createSpacer(), changeValLbl);

        // Error Banner (UangKurangException / StokHabisException)
        Label payErrLbl = new Label();
        payErrLbl.getStyleClass().add("error-text");
        payErrLbl.setWrapText(true);
        HBox payErrBox = new HBox(payErrLbl);
        payErrBox.getStyleClass().add("error-banner");
        payErrBox.setVisible(false);
        payErrBox.setManaged(false);

        Button confirmBtn = new Button("Konfirmasi & Bayar");
        confirmBtn.getStyleClass().add("btn-primary");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        confirmBtn.setPrefHeight(46);

        // Helper kalkulasi grand total & kembalian
        Runnable updateTotalsAndChange = () -> {
            double disc = activeDiskon.get().hitungDiskon(finalSubtotal);
            double grand = Math.round((finalSubtotal + finalPb1 - disc) * 100.0) / 100.0;
            discValLbl.setText(disc > 0 ? "- " + UiComponents.formatRupiah(disc) : "Rp 0");
            grandTotalLbl.setText(UiComponents.formatRupiah(grand));

            if ("Cash".equals(activeMethod.get())) {
                double paid = parseNominal(cashField.getText());
                double change = paid - grand;
                if (paid <= 0) {
                    changeValLbl.setText("Rp 0");
                    changeValLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
                } else if (change < 0) {
                    changeValLbl.setText("Kurang " + UiComponents.formatRupiah(Math.abs(change)));
                    changeValLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;");
                } else {
                    changeValLbl.setText(UiComponents.formatRupiah(change));
                    changeValLbl.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #15803D;");
                }
            }
        };

        Runnable syncMethodUI = () -> {
            String m = activeMethod.get();
            styleMethodBtn(cashTab, "Cash".equals(m));
            styleMethodBtn(qrisTab, "QRIS".equals(m));
            styleMethodBtn(debitTab, "DEBIT".equals(m));

            boolean isCash = "Cash".equals(m);
            cashSection.setVisible(isCash);
            cashSection.setManaged(isCash);
            changeBox.setVisible(isCash);
            changeBox.setManaged(isCash);

            nonCashInfo.setVisible(!isCash);
            nonCashInfo.setManaged(!isCash);
            if ("QRIS".equals(m)) {
                nonCashTitle.setText("Pembayaran QRIS (Nominal Pas)");
            } else if ("DEBIT".equals(m)) {
                nonCashTitle.setText("Pembayaran Kartu DEBIT (Nominal Pas)");
            }

            payErrBox.setVisible(false);
            payErrBox.setManaged(false);
            updateTotalsAndChange.run();
        };

        cashTab.setOnAction(e -> { activeMethod.set("Cash"); syncMethodUI.run(); });
        qrisTab.setOnAction(e -> { activeMethod.set("QRIS"); syncMethodUI.run(); });
        debitTab.setOnAction(e -> { activeMethod.set("DEBIT"); syncMethodUI.run(); });

        cashField.textProperty().addListener((obs, o, n) -> {
            payErrBox.setVisible(false);
            payErrBox.setManaged(false);
            updateTotalsAndChange.run();
        });

        applyMemberBtn.setOnAction(e -> {
            String code = memberField.getText() == null ? "" : memberField.getText().trim();
            if (code.isEmpty()) {
                activeDiskon.set(new TanpaDiskon());
                memberStatusLbl.setVisible(false);
                memberStatusLbl.setManaged(false);
            } else if (code.length() >= 4) {
                activeDiskon.set(new DiskonMember());
                double disc = activeDiskon.get().hitungDiskon(finalSubtotal);
                memberStatusLbl.setText("Member aktif (Diskon 10% - " + UiComponents.formatRupiah(disc) + ")");
                memberStatusLbl.setStyle("-fx-background-color: #DCFCE7; -fx-border-color: #86EFAC; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 6 10; -fx-text-fill: #15803D; -fx-font-size: 11px; -fx-font-weight: bold;");
                memberStatusLbl.setVisible(true);
                memberStatusLbl.setManaged(true);
            } else {
                activeDiskon.set(new TanpaDiskon());
                memberStatusLbl.setText("Kode member minimal 4 karakter.");
                memberStatusLbl.setStyle("-fx-background-color: #FEE2E2; -fx-border-color: #FCA5A5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 6 10; -fx-text-fill: #B91C1C; -fx-font-size: 11px; -fx-font-weight: bold;");
                memberStatusLbl.setVisible(true);
                memberStatusLbl.setManaged(true);
            }
            updateTotalsAndChange.run();
        });

        confirmBtn.setOnAction(e -> {
            double disc = activeDiskon.get().hitungDiskon(finalSubtotal);
            double grand = Math.round((finalSubtotal + finalPb1 - disc) * 100.0) / 100.0;

            Pembayaran metode;
            double uangDibayar;
            String m = activeMethod.get();

            if ("Cash".equals(m)) {
                metode = new Tunai();
                uangDibayar = parseNominal(cashField.getText());
            } else if ("QRIS".equals(m)) {
                metode = new Qris();
                uangDibayar = grand;
            } else {
                metode = new DebitPembayaran();
                uangDibayar = grand;
            }

            try {
                Pesanan pesanan = ctx.getKasirService().buatPesanan(
                        ctx.getCurrentUser().getNamaLengkap(),
                        items,
                        activeDiskon.get(),
                        metode,
                        uangDibayar
                );
                ctx.recordOrderMeta(pesanan, ctx.getDraftNamaCustomer(), ctx.getDraftTipePesanan());
                resultRef.set(pesanan);
                dialog.close();
            } catch (UangKurangException | StokHabisException | DataTidakValidException | IllegalArgumentException ex) {
                payErrLbl.setText(ex.getMessage());
                payErrBox.setVisible(true);
                payErrBox.setManaged(true);
            }
        });

        rightCol.getChildren().addAll(methTitle, methodTabs, cashSection, nonCashInfo, changeBox, payErrBox, confirmBtn);

        syncMethodUI.run();
        cols.getChildren().addAll(leftCol, rightCol);
        card.getChildren().addAll(header, cols);

        StackPane backdrop = new StackPane(card);
        backdrop.setPadding(new Insets(24));
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.48);");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) dialog.close();
        });

        Scene scene = new Scene(backdrop, owner.getWidth(), owner.getHeight());
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(PaymentDialog.class.getResource("/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.setX(owner.getX());
        dialog.setY(owner.getY());
        dialog.showAndWait();

        return Optional.ofNullable(resultRef.get());
    }

    private static HBox createLine(String label, Label valueLabel, boolean isTotal) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        if (isTotal) {
            l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        } else {
            l.getStyleClass().add("muted-text");
        }
        row.getChildren().addAll(l, UiComponents.createSpacer(), valueLabel);
        return row;
    }

    private static void styleMethodBtn(Button btn, boolean active) {
        btn.getStyleClass().removeAll("btn-primary", "filter-chip");
        btn.getStyleClass().add(active ? "btn-primary" : "filter-chip");
    }

    private static double parseNominal(String raw) {
        if (raw == null || raw.isBlank()) return 0.0;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Adapter metode pembayaran DEBIT di layer GUI (implementasi interface Pembayaran)
     * agar tidak mengubah package backend payment/.
     */
    private static class DebitPembayaran implements Pembayaran {
        @Override
        public boolean bayar(double total, double uang) throws UangKurangException {
            if (uang < total) {
                throw new UangKurangException(total, uang);
            }
            return true;
        }

        @Override
        public String getNama() {
            return "Debit";
        }
    }
}
