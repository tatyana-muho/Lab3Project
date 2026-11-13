package com.lab3.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public class Ship extends WaterTransport implements Comparable<Ship> {
    private int id;
    private String type;
    private String model;
    private int enginePower;
    private int maxSpeed;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;
    private double price;

    public Ship() {
        this.type = "Неизвестно";
        this.model = "Неизвестно";
    }

    public Ship(int id, String type, String model, int enginePower, int maxSpeed, LocalDate releaseDate, double price) {
        this.id = id;
        this.type = type;
        this.model = model;
        this.enginePower = enginePower;
        this.maxSpeed = maxSpeed;
        this.releaseDate = releaseDate;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getEnginePower() { return enginePower; }
    public void setEnginePower(int enginePower) { this.enginePower = enginePower; }
    public int getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("ID: %d | Тип: %s | Модель: %s | Мощность: %d л.с. | Скорость: %d уз. | Дата: %s | Цена: %.0f",
                id, type, model, enginePower, maxSpeed, releaseDate, price);
    }

    @Override
    public String getInfo() {
        return toString();
    }

    @Override
    public int compareTo(Ship other) {
        if (other == null) return 1;
        return Double.compare(this.price, other.price);
    }
}