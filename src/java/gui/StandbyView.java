package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Halaman Awal (Standby Monitor Kasir) dengan jam & tanggal real-time.
 */
public class StandbyView extends BorderPane {

    public StandbyView(AppContext ctx, Runnable onStartShift) {
        setTop(UiComponents.createAuthHeader("POS Terminal #01 • Online"));

        StackPane centerStack = UiComponents.createOceanWaveBackdrop();

        VBox card = new VBox(18);
        card.getStyleClass().add("auth-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(680);
        card.setMaxHeight(470);
        card.setPadding(new Insets(38, 56, 38, 56));

        var logo = UiComponents.createBrandLogo(true);
        logo.setAlignment(Pos.CENTER);

        Label tagline = new Label("KOPI  |  CERITA  |  JEDA");
        tagline.getStyleClass().add("caption-micro");
        tagline.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748B;");

        // Jam & Tanggal Besar Real-Time
        VBox clockBox = new VBox(6);
        clockBox.getStyleClass().add("clock-box");
        clockBox.setAlignment(Pos.CENTER);
        clockBox.setMaxWidth(Double.MAX_VALUE);

        Label clockLabel = new Label("00:00:00");
        clockLabel.getStyleClass().add("standby-clock");

        Label dateLabel = new Label();
        dateLabel.getStyleClass().add("standby-date");

        ctx.addClockListener((now, timeStr) -> {
            clockLabel.setText(timeStr);
            dateLabel.setText(now.format(AppContext.FMT_HARI_TANGGAL));
        });

        clockBox.getChildren().addAll(clockLabel, dateLabel);

        VBox welcomeBox = new VBox(4);
        welcomeBox.setAlignment(Pos.CENTER);
        Label welcomeTitle = new Label("Selamat Datang di BIRU123 POS Kasir");
        welcomeTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label welcomeSub = new Label("Siap melayani pesanan kopi, pastry, dan antrian barista secara real-time.");
        welcomeSub.getStyleClass().add("muted-text");
        welcomeSub.setWrapText(true);
        welcomeBox.getChildren().addAll(welcomeTitle, welcomeSub);

        Button startBtn = new Button("Mulai Shift  →");
        startBtn.getStyleClass().add("btn-primary");
        startBtn.setPrefWidth(260);
        startBtn.setPrefHeight(48);
        startBtn.setStyle("-fx-font-size: 14px;");
        startBtn.setOnAction(e -> onStartShift.run());

        card.getChildren().addAll(logo, tagline, clockBox, welcomeBox, startBtn);
        centerStack.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);

        setCenter(centerStack);
    }
}
