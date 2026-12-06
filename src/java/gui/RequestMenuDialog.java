package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.ItemPesanan;
import model.Makanan;
import model.Minuman;
import model.Produk;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Modal Pop-up Kustomisasi Menu (Minuman & Makanan).
 * - Minuman: Ukuran (Regular / Large +Rp5.000 sesuai Minuman.java), Tipe/Es, Gula, Catatan.
 * - Makanan: Porsi (Reguler / Jumbo +Rp8.000 sesuai Makanan.java), Saus, Pedas, Hangatkan (Pastry), Catatan.
 * - Custom request tambahan digabung rapi ke field catatan ItemPesanan tanpa mengubah backend.
 */
public final class RequestMenuDialog {

    private RequestMenuDialog() {}

    public static Optional<ItemPesanan> show(Stage owner, Produk produk, int alreadyInCartQty) {
        boolean isMinuman = produk instanceof Minuman;
        int maxQty = Math.max(1, produk.getStok() - alreadyInCartQty);

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);

        AtomicReference<ItemPesanan> resultRef = new AtomicReference<>(null);
        AtomicReference<String> selectedVarian = new AtomicReference<>(
                isMinuman ? Minuman.VARIAN_REGULAR : Makanan.VARIAN_REGULER
        );
        AtomicReference<String> selectedTemp = new AtomicReference<>("Ice (Less Ice)");
        AtomicReference<String> selectedSugar = new AtomicReference<>("Less Sugar");
        AtomicReference<String> selectedSauce = new AtomicReference<>("Tanpa Saus Tambahan");
        AtomicReference<String> selectedSpice = new AtomicReference<>("Tidak Pedas");
        AtomicInteger qty = new AtomicInteger(1);

        VBox card = new VBox(0);
        card.getStyleClass().add("modal-card");
        card.setPrefWidth(540);
        card.setMaxWidth(540);

        // Header
        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleStack = new VBox(2);
        Label title = new Label(produk.getNama());
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        Label sub = new Label(UiComponents.mapCategoryGroup(produk.getKategori())
                + " | Harga Dasar " + UiComponents.formatRupiah(produk.getHargaDasar())
                + " | Sisa Stok: " + produk.getStok());
        sub.getStyleClass().add("caption-micro");
        titleStack.getChildren().addAll(title, sub);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #D6DFE8; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-font-weight: bold; -fx-text-fill: #475569;");
        closeBtn.setMinSize(32, 32);
        closeBtn.setOnAction(e -> dialog.close());

        header.getChildren().addAll(titleStack, UiComponents.createSpacer(), closeBtn);

        // Body
        VBox body = new VBox(15);
        body.setPadding(new Insets(18, 22, 18, 22));

        Label totalPreviewLbl = new Label();
        totalPreviewLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");

        Runnable refreshPrice = () -> {
            double unitPrice = produk.hitungHargaAkhir(selectedVarian.get());
            totalPreviewLbl.setText(UiComponents.formatRupiah(unitPrice * qty.get()));
        };

        CheckBox warmCheck = new CheckBox("Hangatkan di oven sebelum disajikan (khusus Pastry / Roti)");
        warmCheck.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        if (isMinuman) {
            // 1. Ukuran (sesuai Minuman.java: Regular / Large +5000)
            body.getChildren().add(createOptionGroup(
                    "1. Pilih Ukuran",
                    new String[][]{
                            {Minuman.VARIAN_REGULAR, "+Rp 0"},
                            {Minuman.VARIAN_LARGE, "+Rp 5.000"}
                    },
                    selectedVarian,
                    refreshPrice
            ));

            // 2. Tipe & Level Es
            body.getChildren().add(createOptionGroup(
                    "2. Tipe Penyajian & Es",
                    new String[][]{
                            {"Hot", "Tanpa Es"},
                            {"Ice (Less Ice)", "Es Sedikit"},
                            {"Ice (Normal Ice)", "Es Standar"}
                    },
                    selectedTemp,
                    null
            ));

            // 3. Level Gula
            body.getChildren().add(createOptionGroup(
                    "3. Level Gula",
                    new String[][]{
                            {"No Sugar", "0%"},
                            {"Less Sugar", "50%"},
                            {"Normal Sugar", "100%"}
                    },
                    selectedSugar,
                    null
            ));
        } else {
            // 1. Porsi (sesuai Makanan.java: Reguler / Jumbo +8000)
            body.getChildren().add(createOptionGroup(
                    "1. Pilihan Porsi",
                    new String[][]{
                            {Makanan.VARIAN_REGULER, "+Rp 0"},
                            {Makanan.VARIAN_JUMBO, "+Rp 8.000"}
                    },
                    selectedVarian,
                    refreshPrice
            ));

            boolean isPastry = produk.getKategori().toLowerCase().contains("pastry")
                    || produk.getNama().toLowerCase().contains("croissant")
                    || produk.getNama().toLowerCase().contains("pain");

            if (isPastry) {
                HBox warmBox = new HBox(10, warmCheck);
                warmBox.setAlignment(Pos.CENTER_LEFT);
                warmBox.setPadding(new Insets(12, 14, 12, 14));
                warmBox.setStyle("-fx-background-color: #F9F6ED; -fx-border-color: #FCD34D; -fx-border-radius: 10; -fx-background-radius: 10;");
                warmCheck.setSelected(true);
                body.getChildren().add(warmBox);
            } else {
                // Saus & Pedas untuk makanan berat / snack
                body.getChildren().add(createOptionGroup(
                        "2. Pilihan Saus",
                        new String[][]{
                                {"Tanpa Saus Tambahan", "Standar"},
                                {"Cheese Sauce", "Favorit"},
                                {"BBQ Smoky", "Gurih"},
                                {"Sambal", "Pedas"}
                        },
                        selectedSauce,
                        null
                ));

                body.getChildren().add(createOptionGroup(
                        "3. Level Pedas",
                        new String[][]{
                                {"Tidak Pedas", "Level 0"},
                                {"Pedas Sedang", "Level 1"},
                                {"Extra Pedas", "Level 2"}
                        },
                        selectedSpice,
                        null
                ));
            }
        }

        // Catatan tambahan
        VBox noteGroup = new VBox(5);
        Label noteLbl = new Label("Catatan Tambahan (Opsional)");
        noteLbl.getStyleClass().add("label-small");
        TextField noteField = new TextField();
        noteField.setPromptText("Contoh: saus dipisah, potong jadi 2, gelas terpisah...");
        noteField.getStyleClass().add("input-field");
        noteGroup.getChildren().addAll(noteLbl, noteField);
        body.getChildren().add(noteGroup);

        // Error inline jika batas stok atau karakter terlampaui
        Label errLbl = new Label();
        errLbl.getStyleClass().add("error-text");
        errLbl.setVisible(false);
        errLbl.setManaged(false);
        body.getChildren().add(errLbl);

        // Footer: Total Preview + Qty Stepper + Tambah ke Keranjang
        HBox footer = new HBox(14);
        footer.getStyleClass().add("modal-footer");
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox priceBox = new VBox(1);
        Label pCap = new Label("Total Harga");
        pCap.getStyleClass().add("caption-micro");
        priceBox.getChildren().addAll(pCap, totalPreviewLbl);

        HBox qtyBox = new HBox(6);
        qtyBox.getStyleClass().add("qty-box");
        qtyBox.setAlignment(Pos.CENTER);
        Label qtyLbl = new Label("1");
        qtyLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-min-width: 24; -fx-alignment: center;");
        Button minusBtn = new Button("−");
        minusBtn.getStyleClass().add("qty-btn");
        Button plusBtn = new Button("+");
        plusBtn.getStyleClass().add("qty-btn");

        minusBtn.setOnAction(e -> {
            if (qty.get() > 1) {
                qty.decrementAndGet();
                qtyLbl.setText(String.valueOf(qty.get()));
                refreshPrice.run();
            }
        });
        plusBtn.setOnAction(e -> {
            if (qty.get() < maxQty) {
                qty.incrementAndGet();
                qtyLbl.setText(String.valueOf(qty.get()));
                refreshPrice.run();
            }
        });
        qtyBox.getChildren().addAll(minusBtn, qtyLbl, plusBtn);

        Button addBtn = new Button("Tambah ke Keranjang");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            List<String> parts = new ArrayList<>();
            if (isMinuman) {
                parts.add(selectedTemp.get());
                parts.add(selectedSugar.get());
            } else {
                boolean isPastry = produk.getKategori().toLowerCase().contains("pastry")
                        || produk.getNama().toLowerCase().contains("croissant")
                        || produk.getNama().toLowerCase().contains("pain");
                if (isPastry) {
                    if (warmCheck.isSelected()) parts.add("Hangatkan");
                } else {
                    if (!"Tanpa Saus Tambahan".equals(selectedSauce.get())) {
                        parts.add(selectedSauce.get());
                    }
                    parts.add(selectedSpice.get());
                }
            }
            String extra = noteField.getText() == null ? "" : noteField.getText().trim();
            if (!extra.isEmpty()) {
                parts.add(extra);
            }
            String combinedNote = String.join(" | ", parts);
            if (combinedNote.length() > 150) {
                combinedNote = combinedNote.substring(0, 150);
            }
            try {
                ItemPesanan item = new ItemPesanan(produk, selectedVarian.get(), qty.get(), combinedNote);
                resultRef.set(item);
                dialog.close();
            } catch (IllegalArgumentException ex) {
                errLbl.setText(ex.getMessage());
                errLbl.setVisible(true);
                errLbl.setManaged(true);
            }
        });

        footer.getChildren().addAll(priceBox, UiComponents.createSpacer(), qtyBox, addBtn);

        refreshPrice.run();
        card.getChildren().addAll(header, body, footer);

        StackPane backdrop = new StackPane(card);
        backdrop.setPadding(new Insets(24));
        backdrop.setStyle("-fx-background-color: rgba(15, 23, 42, 0.48);");
        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) dialog.close();
        });

        Scene scene = new Scene(backdrop, owner.getWidth(), owner.getHeight());
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().add(RequestMenuDialog.class.getResource("/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.setX(owner.getX());
        dialog.setY(owner.getY());
        dialog.showAndWait();

        return Optional.ofNullable(resultRef.get());
    }

    private static VBox createOptionGroup(
            String groupTitle,
            String[][] options,
            AtomicReference<String> selectedRef,
            Runnable onChange
    ) {
        VBox group = new VBox(7);
        Label lbl = new Label(groupTitle);
        lbl.getStyleClass().add("label-small");

        HBox row = new HBox(8);
        List<VBox> chips = new ArrayList<>();

        Runnable syncStyles = () -> {
            for (int i = 0; i < chips.size(); i++) {
                VBox chip = chips.get(i);
                boolean active = options[i][0].equals(selectedRef.get());
                chip.getStyleClass().remove("option-chip-active");
                if (active) chip.getStyleClass().add("option-chip-active");
            }
        };

        for (String[] opt : options) {
            VBox chip = new VBox(2);
            chip.getStyleClass().add("option-chip");
            chip.setAlignment(Pos.CENTER);
            HBox.setHgrow(chip, Priority.ALWAYS);
            chip.setMaxWidth(Double.MAX_VALUE);

            Label main = new Label(opt[0]);
            main.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
            Label sub = new Label(opt[1]);
            sub.getStyleClass().add("caption-micro");
            chip.getChildren().addAll(main, sub);

            chip.setOnMouseClicked(e -> {
                selectedRef.set(opt[0]);
                syncStyles.run();
                if (onChange != null) onChange.run();
            });
            chips.add(chip);
            row.getChildren().add(chip);
        }
        syncStyles.run();

        group.getChildren().addAll(lbl, row);
        return group;
    }
}
