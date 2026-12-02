package com.lab3.model.builder;

public class CargoShipBuilder extends BaseShipBuilder {
    @Override
    public void buildType() {
        ship.setType("Сухогруз");
    }
}