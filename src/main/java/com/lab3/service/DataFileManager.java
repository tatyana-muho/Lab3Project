package com.lab3.service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public final class DataFileManager {
    private static volatile DataFileManager instance;
    private final String filePath;

    private DataFileManager() {
        this.filePath = "ships.txt";
    }

    private DataFileManager(String customPath) {
        this.filePath = customPath;
    }

    public static DataFileManager getInstance() {
        if (instance == null) {
            synchronized (DataFileManager.class) {
                if (instance == null) {
                    instance = new DataFileManager();
                }
            }
        }
        return instance;
    }

    public String getFilePath() {
        return filePath;
    }

    public void ensureFileExists() throws IOException {
        File f = new File(filePath);
        if (!f.exists()) {
            f.createNewFile();
        }
    }

    public List<String> readLines() throws IOException {
        ensureFileExists();
        return Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
    }

    public void writeLines(List<String> lines) throws IOException {
        Files.write(Paths.get(filePath), lines, StandardCharsets.UTF_8);
    }

    public void appendLine(String line) throws IOException {
        ensureFileExists();
        Files.write(Paths.get(filePath),
                (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                java.nio.file.StandardOpenOption.APPEND);
    }
}