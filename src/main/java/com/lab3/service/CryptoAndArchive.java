package com.lab3.service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class CryptoAndArchive {

    public static String computeMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String xorEncryptDecrypt(String text, String key) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append((char) (text.charAt(i) ^ key.charAt(i % key.length())));
        }
        return sb.toString();
    }

    public static void createZipArchive(String sourceFile, String zipFile) throws IOException {
        File zip = new File(zipFile);
        if (zip.exists()) zip.delete();

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zip))) {
            ZipEntry entry = new ZipEntry(new File(sourceFile).getName());
            zos.putNextEntry(entry);
            byte[] bytes = Files.readAllBytes(Paths.get(sourceFile));
            zos.write(bytes);
            zos.closeEntry();
        }
    }
}