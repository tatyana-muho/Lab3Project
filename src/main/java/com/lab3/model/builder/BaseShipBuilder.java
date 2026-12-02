package com.lab3.model.builder;

import com.lab3.model.Ship;
import java.time.LocalDate;

public abstract class BaseShipBuilder implements ShipBuilder {
    protected Ship ship;

    public BaseShipBuilder() {
        this.ship = new Ship();
    }

    @Override
    public void reset() {
        this.ship = new Ship();
    }

    @Override
    public void buildId(int id) { ship.setId(id); }

    @Override
    public void buildModel(String model) { ship.setModel(model); }

    @Override
    public void buildEnginePower(int power) { ship.setEnginePower(power); }

    @Override
    public void buildMaxSpeed(int speed) { ship.setMaxSpeed(speed); }

    @Override
    public void buildReleaseDate(String date) { ship.setReleaseDate(LocalDate.parse(date)); }

    @Override
    public void buildPrice(double price) { ship.setPrice(price); }

    @Override
    public Ship getResult() { return ship; }
}