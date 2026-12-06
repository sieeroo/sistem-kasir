package gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Pesanan;

/**
 * Entry point utama aplikasi desktop JavaFX "BIRU123 — POS Kasir Kafe".
 * Mengelola navigasi seluruh layar, sinkronisasi real-time clock & thread Barista,
 * serta graceful shutdown saat jendela aplikasi ditutup.
 */
public class MainApp extends Application {

    private Stage primaryStage;
    private Scene mainScene;
    private AppContext ctx;

    private KatalogView activeKatalogView;
    private AntrianView activeAntrianView;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.ctx = new AppContext();
        this.ctx.startServices();

        stage.setTitle("BIRU123 — POS Kasir Kafe");
        stage.setMinWidth(1080);
        stage.setMinHeight(680);

        StandbyView initialView = new StandbyView(ctx, this::showLogin);
        mainScene = new Scene(initialView, 1280, 800);
        mainScene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setScene(mainScene);
        stage.centerOnScreen();

        // Graceful Shutdown: hentikan Timeline jam & ExecutorService Barista dengan bersih
        stage.setOnCloseRequest(event -> {
            disposeActiveViews();
            ctx.shutdown();
            Platform.exit();
        });

        stage.show();
    }

    @Override
    public void stop() {
        if (ctx != null) {
            ctx.shutdown();
        }
    }

    private void disposeActiveViews() {
        ctx.clearClockListeners();
        if (activeKatalogView != null) {
            activeKatalogView.dispose();
            activeKatalogView = null;
        }
        if (activeAntrianView != null) {
            activeAntrianView.dispose();
            activeAntrianView = null;
        }
    }

    private void switchRoot(Parent root) {
        mainScene.setRoot(root);
    }

    private void showStandby() {
        disposeActiveViews();
        switchRoot(new StandbyView(ctx, this::showLogin));
    }

    private void showLogin() {
        disposeActiveViews();
        switchRoot(new LoginView(
                ctx,
                user -> {
                    ctx.setCurrentUser(user);
                    ctx.clearKeranjang();
                    navigateTo("Katalog");
                },
                this::showStandby
        ));
    }

    private void navigateTo(String destination) {
        disposeActiveViews();
        Runnable logoutHandler = () -> UiComponents.showLogoutDialog(primaryStage, ctx, () -> {
            ctx.setCurrentUser(null);
            ctx.clearKeranjang();
            showStandby();
        });

        switch (destination) {
            case "Antrian" -> {
                activeAntrianView = new AntrianView(ctx, this::navigateTo, logoutHandler);
                switchRoot(activeAntrianView);
            }
            case "Kelola Menu" -> {
                if (ctx.isAdmin()) {
                    switchRoot(new KelolaMenuView(primaryStage, ctx, this::navigateTo, logoutHandler));
                } else {
                    navigateTo("Katalog");
                }
            }
            case "Riwayat" -> {
                if (ctx.isAdmin()) {
                    switchRoot(new RiwayatView(ctx, this::navigateTo, this::showReceipt, logoutHandler));
                } else {
                    navigateTo("Katalog");
                }
            }
            case "Katalog" -> {
                activeKatalogView = new KatalogView(primaryStage, ctx, this::navigateTo, this::showReceipt, logoutHandler);
                switchRoot(activeKatalogView);
            }
            default -> navigateTo("Katalog");
        }
    }

    private void showReceipt(Pesanan pesanan) {
        disposeActiveViews();
        Runnable logoutHandler = () -> UiComponents.showLogoutDialog(primaryStage, ctx, () -> {
            ctx.setCurrentUser(null);
            ctx.clearKeranjang();
            showStandby();
        });
        switchRoot(new ReceiptView(primaryStage, ctx, pesanan, this::navigateTo, logoutHandler));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
