package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.ItemPesanan;
import model.Pesanan;
import util.FileHelper;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

/**
 * Halaman Penuh Preview Struk (Vertical Scrollable) sesuai desain Figma user.
 * Terintegrasi langsung dengan file struk .txt yang dihasilkan StrukPrinter dan transaksi.csv.
 */
public class ReceiptView extends BorderPane {

    private static final DateTimeFormatter FMT_WAKTU =
            DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy - HH:mm 'WIB'", AppContext.LOCALE_ID);

    public ReceiptView(
            Stage stage,
            AppContext ctx,
            Pesanan pesanan,
            Consumer<String> onNavigate,
            Runnable onLogoutClick
    ) {
        setTop(UiComponents.createGlobalHeader(ctx, "", onNavigate, onLogoutClick));

        // Seluruh halaman berada di latar Ocean Blue & bisa di-scroll vertikal
        VBox pageContent = new VBox(20);
        pageContent.setAlignment(Pos.TOP_CENTER);
        pageContent.setPadding(new Insets(28, 32, 48, 32));
        pageContent.setStyle("-fx-background-color: #3A79A6;");

        // Kertas Struk Thermal Cream (#F9F6ED)
        VBox paper = new VBox(12);
        paper.getStyleClass().add("receipt-paper");
        paper.setAlignment(Pos.TOP_CENTER);
        paper.setPrefWidth(520);
        paper.setMaxWidth(520);

        HBox logo = UiComponents.createBrandLogo(false);
        logo.setAlignment(Pos.CENTER);

        Label cafeName = new Label("BIRU123 CAFFE & EATERY");
        cafeName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");

        Label addr = new Label("Jl. Lovely Naturals No. 2, Surakarta\nIG : @biru123caffe | Wi-Fi : biru123caffe (Pass: pesandulukak)");
        addr.getStyleClass().add("caption-micro");
        addr.setStyle("-fx-text-alignment: center; -fx-alignment: center;");
        addr.setWrapText(true);

        paper.getChildren().addAll(logo, cafeName, addr, createDash());

        AppContext.OrderMeta meta = ctx.getOrderMeta(pesanan.getId());

        paper.getChildren().addAll(
                createMetaRow("No. Order", pesanan.getId()),
                createMetaRow("Tanggal & Jam", pesanan.getWaktu().format(FMT_WAKTU)),
                createMetaRow("Kasir Bertugas", pesanan.getNamaKasir()),
                createMetaRow("Customer", meta.customerName()),
                createMetaRow("Tipe Pesanan", meta.tipePesanan()),
                createDash()
        );

        // Daftar item (jika dari sesi aktif ada List<ItemPesanan>; jika dari Riwayat CSV bisa baca file struk .txt)
        if (!pesanan.getItems().isEmpty()) {
            for (ItemPesanan item : pesanan.getItems()) {
                VBox blk = new VBox(2);
                blk.setMaxWidth(Double.MAX_VALUE);
                HBox top = new HBox(8);
                Label nm = new Label(item.getJumlah() + "x " + item.getProduk().getNama() + " (" + item.getVarian() + ")");
                nm.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
                Label pr = new Label(UiComponents.formatRupiah(item.getSubtotal()));
                pr.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
                top.getChildren().addAll(nm, UiComponents.createSpacer(), pr);
                blk.getChildren().add(top);

                if (item.getCatatan() != null && !item.getCatatan().isBlank()) {
                    Label note = new Label(item.getCatatan());
                    note.getStyleClass().add("caption-micro");
                    note.setWrapText(true);
                    blk.getChildren().add(note);
                }
                paper.getChildren().add(blk);
            }
        } else {
            Label csvNote = new Label("Detail item tersimpan pada file struk cetak (.txt). Klik 'Lihat File Struk (.txt)' di bawah untuk detail penuh.");
            csvNote.getStyleClass().add("caption-micro");
            csvNote.setWrapText(true);
            paper.getChildren().add(csvNote);
        }

        paper.getChildren().add(createDash());

        // Ringkasan Total
        paper.getChildren().addAll(
                createTotalRow("Subtotal", UiComponents.formatRupiah(pesanan.getSubtotal()), false, "#0F172A"),
                createTotalRow("Diskon Member", pesanan.getDiskon() > 0 ? "- " + UiComponents.formatRupiah(pesanan.getDiskon()) : "Rp 0", false, "#15803D"),
                createTotalRow("Tax (PB1 10%)", UiComponents.formatRupiah(pesanan.getPb1()), false, "#0F172A"),
                createTotalRow("TOTAL BAYAR", UiComponents.formatRupiah(pesanan.getTotal()), true, "#1A6BA4"),
                createTotalRow("Metode Pembayaran", pesanan.getMetodeBayar(), false, "#0F172A")
        );

        if ("Tunai".equalsIgnoreCase(pesanan.getMetodeBayar()) && pesanan.getUangDibayar() > 0) {
            paper.getChildren().addAll(
                    createTotalRow("Uang Diterima", UiComponents.formatRupiah(pesanan.getUangDibayar()), false, "#0F172A"),
                    createTotalRow("Kembalian", UiComponents.formatRupiah(pesanan.getKembalian()), false, "#15803D")
            );
        }

        paper.getChildren().add(createDash());

        // Barcode dekoratif
        HBox barcode = createBarcode();
        Label fileSaved = new Label("Tersimpan: struk/STRUK-" + pesanan.getId() + ".txt  |  data/transaksi.csv");
        fileSaved.getStyleClass().add("caption-micro");

        Label thanks = new Label("Terima kasih telah berkunjung ke BIRU123!");
        thanks.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");

        paper.getChildren().addAll(barcode, thanks, fileSaved);

        // Tombol aksi di bawah struk
        HBox actions = new HBox(12);
        actions.setAlignment(Pos.CENTER);
        actions.setMaxWidth(520);

        Button viewTxtBtn = new Button("Lihat File Struk (.txt)");
        viewTxtBtn.getStyleClass().add("btn-outline");
        viewTxtBtn.setOnAction(e -> openRawStrukPopup(stage, pesanan.getId()));

        Button newOrderBtn = new Button("Selesai & Pesanan Baru →");
        newOrderBtn.getStyleClass().add("btn-outline");
        newOrderBtn.setStyle("-fx-background-color: #FFFFFF; -fx-text-fill: #1A6BA4; -fx-font-weight: bold;");
        newOrderBtn.setOnAction(e -> onNavigate.accept("Katalog"));

        actions.getChildren().add(viewTxtBtn);
        if (ctx.isAdmin()) {
            Button histBtn = new Button("Riwayat Transaksi");
            histBtn.getStyleClass().add("btn-secondary");
            histBtn.setOnAction(e -> onNavigate.accept("Riwayat"));
            actions.getChildren().add(histBtn);
        }
        actions.getChildren().add(newOrderBtn);

        pageContent.getChildren().addAll(paper, actions);

        ScrollPane scroll = new ScrollPane(pageContent);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #3A79A6; -fx-background-color: #3A79A6;");
        setCenter(scroll);
    }

    private void openRawStrukPopup(Stage owner, String pesananId) {
        String path = "struk" + File.separator + "STRUK-" + pesananId + ".txt";
        String content;
        try {
            List<String> lines = FileHelper.bacaFile(path);
            if (lines.isEmpty()) {
                content = "File struk belum ditemukan di: " + path;
            } else {
                content = String.join("\n", lines);
            }
        } catch (IOException e) {
            content = "Gagal membaca file struk: " + e.getMessage();
        }

        Stage popup = new Stage();
        popup.initOwner(owner);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("File Struk - " + pesananId);

        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px;");

        Button close = new Button("Tutup");
        close.getStyleClass().add("btn-primary");
        close.setOnAction(e -> popup.close());

        VBox box = new VBox(12, area, close);
        box.setPadding(new Insets(16));
        box.setAlignment(Pos.CENTER_RIGHT);
        VBox.setVgrow(area, Priority.ALWAYS);

        Scene sc = new Scene(box, 440, 520);
        sc.getStylesheets().add(ReceiptView.class.getResource("/style.css").toExternalForm());
        popup.setScene(sc);
        popup.showAndWait();
    }

    private static Label createDash() {
        Label d = new Label("----------------------------------------------------------------------");
        d.getStyleClass().add("caption-micro");
        return d;
    }

    private static HBox createMetaRow(String k, String v) {
        HBox r = new HBox(8);
        r.setMaxWidth(Double.MAX_VALUE);
        Label kl = new Label(k);
        kl.getStyleClass().add("caption-micro");
        Label vl = new Label(v);
        vl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        r.getChildren().addAll(kl, UiComponents.createSpacer(), vl);
        return r;
    }

    private static HBox createTotalRow(String k, String v, boolean big, String colorHex) {
        HBox r = new HBox(8);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setAlignment(Pos.CENTER_LEFT);
        Label kl = new Label(k);
        kl.setStyle(big
                ? "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0F172A;"
                : "-fx-font-size: 12px; -fx-text-fill: #475569;");
        Label vl = new Label(v);
        vl.setStyle(String.format(
                "-fx-font-size: %dpx; -fx-font-weight: bold; -fx-text-fill: %s;",
                big ? 20 : 13, colorHex
        ));
        r.getChildren().addAll(kl, UiComponents.createSpacer(), vl);
        return r;
    }

    private static HBox createBarcode() {
        HBox box = new HBox(3);
        box.setAlignment(Pos.CENTER);
        int[] widths = {3, 2, 5, 2, 4, 2, 6, 2, 3, 5, 2, 3, 4, 2, 6, 3, 2, 5, 2, 4, 2, 5, 3, 2, 4, 3};
        for (int w : widths) {
            Rectangle bar = new Rectangle(w, 38, Color.web("#0F172A"));
            box.getChildren().add(bar);
        }
        return box;
    }
}
