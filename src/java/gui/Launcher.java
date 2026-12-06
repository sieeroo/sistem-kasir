package gui;

/**
 * Wrapper launcher agar aplikasi JavaFX dapat langsung dijalankan dari IDE
 * (VS Code / IntelliJ / NetBeans) maupun classpath biasa tanpa perlu setting VM options manual.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
