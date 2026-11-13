package com.lab3.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lab3.model.Ship;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DataManager {

    public static boolean validateAndParse(String[] data, Ship[] out) {
        if (data.length != 7) {
            logError("Неверное количество элементов: " + String.join(";", data));
            return false;
        }
        try {
            int id = Integer.parseInt(data[0].trim());
            String type = data[1].trim();
            String model = data[2].trim();
            int power = Integer.parseInt(data[3].trim());
            int speed = Integer.parseInt(data[4].trim());
            LocalDate date = LocalDate.parse(data[5].trim());
            double price = Double.parseDouble(data[6].trim());

            if (power <= 0 || speed <= 0 || price < 0) {
                throw new IllegalArgumentException("Отрицательные или нулевые параметры.");
            }

            out[0] = new Ship(id, type, model, power, speed, date, price);
            return true;
        } catch (Exception ex) {
            logError("Ошибка парсинга '" + String.join(";", data) + "': " + ex.getMessage());
            return false;
        }
    }

    public static void logError(String message) {
        try (FileWriter fw = new FileWriter("errors.log", true)) {
            fw.write("[" + LocalDateTime.now() + "] ОШИБКА: " + message + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ShipCollection loadFromTxt(String path) {
        ShipCollection collection = new ShipCollection();
        File file = new File(path);
        if (!file.exists()) return collection;

        try {
            List<String> lines = Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) continue;
                String[] parts = line.split(";");
                Ship[] holder = new Ship[1];
                if (validateAndParse(parts, holder)) {
                    collection.add(holder[0]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return collection;
    }

    public static void saveToJson(ShipCollection collection, String path) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.writeValue(new File(path), collection.getShipsList());
    }

    public static ShipCollection loadFromJson(String path) throws IOException {
        ShipCollection collection = new ShipCollection();
        File file = new File(path);
        if (!file.exists()) return collection;

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        List<Ship> list = mapper.readValue(file, new TypeReference<List<Ship>>() {});
        for (Ship s : list) collection.add(s);
        return collection;
    }

    public static void saveToXml(ShipCollection collection, String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<ships>\n");
        for (Ship s : collection.getShipsList()) {
            sb.append("  <ship>\n");
            sb.append("    <id>").append(s.getId()).append("</id>\n");
            sb.append("    <type>").append(escape(s.getType())).append("</type>\n");
            sb.append("    <model>").append(escape(s.getModel())).append("</model>\n");
            sb.append("    <enginePower>").append(s.getEnginePower()).append("</enginePower>\n");
            sb.append("    <maxSpeed>").append(s.getMaxSpeed()).append("</maxSpeed>\n");
            sb.append("    <releaseDate>").append(s.getReleaseDate()).append("</releaseDate>\n");
            sb.append("    <price>").append(s.getPrice()).append("</price>\n");
            sb.append("  </ship>\n");
        }
        sb.append("</ships>\n");
        Files.writeString(Paths.get(path), sb.toString(), StandardCharsets.UTF_8);
    }

    public static ShipCollection loadFromXml(String path) throws Exception {
        ShipCollection collection = new ShipCollection();
        File file = new File(path);
        if (!file.exists()) return collection;

        javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
        org.w3c.dom.Document doc = builder.parse(file);

        doc.getDocumentElement().normalize();

        org.w3c.dom.NodeList nodes = doc.getElementsByTagName("ship");

        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Element el = (org.w3c.dom.Element) nodes.item(i);
            try {
                int id = Integer.parseInt(text(el, "id"));
                String type = text(el, "type");
                String model = text(el, "model");
                int power = Integer.parseInt(text(el, "enginePower"));
                int speed = Integer.parseInt(text(el, "maxSpeed"));
                LocalDate date = LocalDate.parse(text(el, "releaseDate"));
                double price = Double.parseDouble(text(el, "price"));
                collection.add(new Ship(id, type, model, power, speed, date, price));
            } catch (Exception e) {
                System.out.println("Ошибка чтения одного из кораблей из XML: " + e.getMessage());
            }
        }
        return collection;
    }

    private static String text(org.w3c.dom.Element el, String tag) {
        return el.getElementsByTagName(tag).item(0).getTextContent().trim();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}