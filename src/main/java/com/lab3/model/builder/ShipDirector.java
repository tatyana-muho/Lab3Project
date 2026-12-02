package com.lab3.model.builder;

import com.lab3.model.Ship;

public class ShipDirector {
    private ShipBuilder builder;

    public ShipDirector(ShipBuilder builder) {
        this.builder = builder;
    }

    public void setBuilder(ShipBuilder builder) {
        this.builder = builder;
    }

    public Ship construct(int id, String model, int power, int speed, String date, double price) {
        builder.reset();
        builder.buildId(id);
        builder.buildType();
        builder.buildModel(model);
        builder.buildEnginePower(power);
        builder.buildMaxSpeed(speed);
        builder.buildReleaseDate(date);
        builder.buildPrice(price);
        return builder.getResult();
    }
}