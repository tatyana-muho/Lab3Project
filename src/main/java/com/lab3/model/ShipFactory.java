package com.lab3.model;

import java.time.LocalDate;

public class ShipFactory {
    public static Ship createShip(int id, String type, String model, int power, int speed, LocalDate date, double price) {
        return new Ship(id, type, model, power, speed, date, price);
    }
}