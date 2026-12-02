package com.lab3.model.builder;

import com.lab3.model.Ship;

public interface ShipBuilder {
    void buildId(int id);
    void buildType();
    void buildModel(String model);
    void buildEnginePower(int power);
    void buildMaxSpeed(int speed);
    void buildReleaseDate(String date);
    void buildPrice(double price);
    void reset();
    Ship getResult();
}