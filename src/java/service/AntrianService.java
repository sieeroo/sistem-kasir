package java.service;

import model.Pesanan;
import model.StatusPesanan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

public class AntrianService {

    private final BlockingQueue<Pesanan> antrian = new LinkedBlockingQueue<>();
    private final List<Pesanan> daftarAntrianAktif = Collections.synchronizedList(new ArrayList<>());
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private Runnable onUpdateCallback;

    public void mulaiBarista(Runnable onUpdate) {
        this.onUpdateCallback = onUpdate;
        executor.submit(new Barista("Barista 1", antrian, onUpdate));
        executor.submit(new Barista("Barista 2", antrian, onUpdate));
    }

    public void tambahKeAntrian(Pesanan pesanan) {
        pesanan.setStatus(StatusPesanan.MENUNGGU);
        daftarAntrianAktif.add(pesanan);
        antrian.offer(pesanan);
        if (onUpdateCallback != null) {
            javafx.application.Platform.runLater(onUpdateCallback);
        }
    }

    public List<Pesanan> getDaftarAntrianAktif() {
        return new ArrayList<>(daftarAntrianAktif);
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}