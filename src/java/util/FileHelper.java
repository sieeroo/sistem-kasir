package util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileHelper {
    public static List<String> bacaFile(String path) throws IOException {
        List<String> hasil = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return hasil;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                if (!baris.trim().isEmpty()) {
                    hasil.add(baris);
                }
            }
        }
        return hasil;
    }

    public static void tulisFile(String path, List<String> barisList) throws IOException {
        cekFolder(path);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(path, false), StandardCharsets.UTF_8))) {
            for (String baris : barisList) {
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static void tambahBaris(String path, String baris, String headerBaru) throws IOException {
        cekFolder(path);
        File file = new File(path);
        boolean fileBaru = !file.exists() || file.length() == 0;

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
            if (fileBaru && headerBaru != null && !headerBaru.isEmpty()) {
                writer.write(headerBaru);
                writer.newLine();
            }
            writer.write(baris);
            writer.newLine();
        }
    }

    public static List<String> bacaBaris(String path) throws IOException {
        return bacaFile(path);
    }

    public static void tulisSemuaBaris(String path, List<String> barisList) throws IOException {
        tulisFile(path, barisList);
    }

    public static void tulisTeks(String path, String konten) throws IOException {
        cekFolder(path);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(path, false), StandardCharsets.UTF_8))) {
            writer.write(konten);
        }
    }

    private static void cekFolder(String path) {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}