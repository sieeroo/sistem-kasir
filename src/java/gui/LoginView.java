package gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import model.User;

import java.util.function.Consumer;

/**
 * Halaman Login Kasir & Admin.
 * - Validasi langsung ke UserRepository (data/users.csv)
 * - Auto-deteksi role (Kasir vs Admin), TANPA tombol dummy Figma
 * - Fitur Show/Hide Password (ikon mata) tersinkronisasi penuh
 * - Menampilkan banner error merah otomatis jika username/password salah
 */
public class LoginView extends BorderPane {

    private boolean passwordVisible = false;

    public LoginView(AppContext ctx, Consumer<User> onLoginSuccess, Runnable onBackToStandby) {
        setTop(UiComponents.createAuthHeader("Autentikasi Kasir & Admin"));

        StackPane centerStack = UiComponents.createOceanWaveBackdrop();

        VBox card = new VBox(18);
        card.getStyleClass().add("auth-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(540);
        card.setMaxHeight(490);
        card.setPadding(new Insets(34, 48, 30, 48));

        VBox head = new VBox(4);
        head.setAlignment(Pos.CENTER);
        Label title = new Label("LOGIN");
        title.getStyleClass().add("login-title");
        Label subtitle = new Label("Masuk dengan akun Kasir atau Admin BIRU123");
        subtitle.getStyleClass().add("muted-text");
        head.getChildren().addAll(title, subtitle);

        VBox form = new VBox(14);
        form.setMaxWidth(Double.MAX_VALUE);

        // Username field
        VBox userGroup = new VBox(5);
        Label userLbl = new Label("Username");
        userLbl.getStyleClass().add("label-small");
        TextField userField = new TextField();
        userField.setPromptText("Masukkan username...");
        userField.getStyleClass().add("input-field");
        userField.setPrefHeight(44);
        userGroup.getChildren().addAll(userLbl, userField);

        // Password field + Eye Toggle (synchronized PasswordField & TextField)
        VBox passGroup = new VBox(5);
        Label passLbl = new Label("Password");
        passLbl.getStyleClass().add("label-small");

        PasswordField hiddenPassField = new PasswordField();
        hiddenPassField.setPromptText("Masukkan password...");
        hiddenPassField.getStyleClass().add("input-field");
        hiddenPassField.setPrefHeight(44);
        hiddenPassField.setPadding(new Insets(10, 44, 10, 14));

        TextField visiblePassField = new TextField();
        visiblePassField.setPromptText("Masukkan password...");
        visiblePassField.getStyleClass().add("input-field");
        visiblePassField.setPrefHeight(44);
        visiblePassField.setPadding(new Insets(10, 44, 10, 14));
        visiblePassField.setVisible(false);
        visiblePassField.setManaged(false);

        // Sinkronisasi dua arah
        hiddenPassField.textProperty().bindBidirectional(visiblePassField.textProperty());

        Button eyeBtn = new Button();
        eyeBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 6;");
        eyeBtn.setGraphic(createEyeIcon(false));
        eyeBtn.setFocusTraversable(false);
        eyeBtn.setOnAction(e -> {
            passwordVisible = !passwordVisible;
            hiddenPassField.setVisible(!passwordVisible);
            hiddenPassField.setManaged(!passwordVisible);
            visiblePassField.setVisible(passwordVisible);
            visiblePassField.setManaged(passwordVisible);
            eyeBtn.setGraphic(createEyeIcon(passwordVisible));
            if (passwordVisible) {
                visiblePassField.requestFocus();
                visiblePassField.positionCaret(visiblePassField.getText().length());
            } else {
                hiddenPassField.requestFocus();
                hiddenPassField.positionCaret(hiddenPassField.getText().length());
            }
        });

        StackPane passStack = new StackPane(hiddenPassField, visiblePassField, eyeBtn);
        StackPane.setAlignment(eyeBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(eyeBtn, new Insets(0, 8, 0, 0));
        passGroup.getChildren().addAll(passLbl, passStack);

        // Banner Error Otomatis (hidden by default)
        HBox errorBanner = new HBox(8);
        errorBanner.getStyleClass().add("error-banner");
        errorBanner.setAlignment(Pos.CENTER_LEFT);
        Label errorText = new Label("Username atau Password yang Anda masukkan salah!");
        errorText.getStyleClass().add("error-text");
        errorBanner.getChildren().add(errorText);
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);

        Runnable clearError = () -> {
            errorBanner.setVisible(false);
            errorBanner.setManaged(false);
            userField.getStyleClass().remove("input-field-error");
            hiddenPassField.getStyleClass().remove("input-field-error");
            visiblePassField.getStyleClass().remove("input-field-error");
        };

        userField.textProperty().addListener((obs, o, n) -> clearError.run());
        hiddenPassField.textProperty().addListener((obs, o, n) -> clearError.run());

        // Action row: Ada Kendala + Tombol Masuk
        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        HBox helpRow = new HBox(4);
        helpRow.setAlignment(Pos.CENTER_LEFT);
        Label help1 = new Label("Ada Kendala? Hubungi");
        help1.getStyleClass().add("muted-text");
        Label help2 = new Label("Manager Kafe");
        help2.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1A6BA4;");
        helpRow.getChildren().addAll(help1, help2);

        Button loginBtn = new Button("Masuk");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setPrefWidth(160);
        loginBtn.setPrefHeight(44);

        Runnable doLogin = () -> {
            String u = userField.getText() == null ? "" : userField.getText().trim();
            String p = hiddenPassField.getText() == null ? "" : hiddenPassField.getText();
            if (u.isEmpty() || p.isEmpty()) {
                errorText.setText("Username dan Password wajib diisi.");
                errorBanner.setVisible(true);
                errorBanner.setManaged(true);
                if (!userField.getStyleClass().contains("input-field-error")) {
                    userField.getStyleClass().add("input-field-error");
                }
                return;
            }
            User loggedIn = ctx.getUserRepository().login(u, p);
            if (loggedIn == null) {
                errorText.setText("Username atau Password yang Anda masukkan salah!");
                errorBanner.setVisible(true);
                errorBanner.setManaged(true);
                if (!userField.getStyleClass().contains("input-field-error")) {
                    userField.getStyleClass().add("input-field-error");
                }
                if (!hiddenPassField.getStyleClass().contains("input-field-error")) {
                    hiddenPassField.getStyleClass().add("input-field-error");
                }
                if (!visiblePassField.getStyleClass().contains("input-field-error")) {
                    visiblePassField.getStyleClass().add("input-field-error");
                }
            } else {
                clearError.run();
                onLoginSuccess.accept(loggedIn);
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        userField.setOnAction(e -> doLogin.run());
        hiddenPassField.setOnAction(e -> doLogin.run());
        visiblePassField.setOnAction(e -> doLogin.run());

        actionRow.getChildren().addAll(helpRow, UiComponents.createSpacer(), loginBtn);

        // Footer timestamp real-time + Kembali Standby
        HBox footerRow = new HBox(10);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        footerRow.setPadding(new Insets(10, 0, 0, 0));
        footerRow.setStyle("-fx-border-color: #E2E8F0 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

        Label footerClock = new Label();
        footerClock.getStyleClass().add("caption-micro");
        ctx.addClockListener((now, timeStr) ->
                footerClock.setText(now.format(AppContext.FMT_TANGGAL_SINGKAT) + " | " + timeStr + " WIB"));

        Button backBtn = new Button("← Kembali ke Standby");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748B; -fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand;");
        backBtn.setOnAction(e -> onBackToStandby.run());

        footerRow.getChildren().addAll(footerClock, UiComponents.createSpacer(), backBtn);

        form.getChildren().addAll(userGroup, passGroup, errorBanner, actionRow);
        card.getChildren().addAll(head, form, footerRow);

        centerStack.getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        setCenter(centerStack);
    }

    private SVGPath createEyeIcon(boolean open) {
        SVGPath svg = new SVGPath();
        if (open) {
            svg.setContent("M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z M12 9a3 3 0 1 0 0 6 3 3 0 1 0 0-6z");
            svg.setStroke(Color.web("#1A6BA4"));
        } else {
            svg.setContent("M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19M1 1l22 22");
            svg.setStroke(Color.web("#64748B"));
        }
        svg.setFill(Color.TRANSPARENT);
        svg.setStrokeWidth(1.8);
        svg.setScaleX(0.8);
        svg.setScaleY(0.8);
        return svg;
    }
}
