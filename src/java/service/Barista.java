package service;

import javafx.application.Platform;
import model.Pesanan;
import model.StatusPesanan;

import java.util.concurrent.BlockingQueue;

public class Barista implements Runnable {

    private final String namaBarista;
    private final BlockingQueue<Pesanan> antrian;
    private final Runnable onUpdate;

    public Barista(String namaBarista, BlockingQueue<Pesanan> antrian, Runnable onUpdate) {
        this.namaBarista = namaBarista;
        this.antrian = antrian;
        this.onUpdate = onUpdate;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Pesanan pesanan = antrian.take();

                pesanan.setStatus(StatusPesanan.DIPROSES);
                kirimUpdateUI();
                System.out.println("[" + namaBarista + "] Memproses pesanan: " + pesanan.getId());

                Thread.sleep(20000);

                pesanan.setStatus(StatusPesanan.SELESAI);
                kirimUpdateUI();
                System.out.println("[" + namaBarista + "] Selesai memproses pesanan: " + pesanan.getId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[" + namaBarista + "] Berhenti bekerja.");
        }
    }

    private void kirimUpdateUI() {
        if (onUpdate != null) {
            Platform.runLater(onUpdate);
        }
    }
}