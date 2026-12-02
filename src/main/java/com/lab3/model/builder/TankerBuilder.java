package com.lab3.model.builder;

public class TankerBuilder extends BaseShipBuilder {
    @Override
    public void buildType() {
        ship.setType("Танкер");
    }
}