package com.lab3.service;

import com.lab3.model.Ship;

import java.util.*;
import java.util.stream.Collectors;

public class ShipCollection implements Iterable<Ship> {
    private final List<Ship> shipsList = new ArrayList<>();
    private final Map<Integer, Ship> shipsMap = new HashMap<>();

    public void add(Ship ship) {
        shipsList.add(ship);
        shipsMap.put(ship.getId(), ship);
    }

    public void remove(int id) {
        shipsList.removeIf(s -> s.getId() == id);
        shipsMap.remove(id);
    }

    public void update(Ship updated) {
        for (int i = 0; i < shipsList.size(); i++) {
            if (shipsList.get(i).getId() == updated.getId()) {
                shipsList.set(i, updated);
                break;
            }
        }
        shipsMap.put(updated.getId(), updated);
    }

    public List<Ship> getShipsList() { return shipsList; }
    public Map<Integer, Ship> getShipsMap() { return shipsMap; }

    public void sortByField(String fieldName, boolean ascending) {
        Comparator<Ship> comparator;
        switch (fieldName.toLowerCase()) {
            case "price":
                comparator = Comparator.comparingDouble(Ship::getPrice);
                break;
            case "speed":
                comparator = Comparator.comparingInt(Ship::getMaxSpeed);
                break;
            case "model":
                comparator = Comparator.comparing(Ship::getModel);
                break;
            default:
                return;
        }
        if (!ascending) comparator = comparator.reversed();
        List<Ship> sorted = shipsList.stream().sorted(comparator).collect(Collectors.toList());
        shipsList.clear();
        shipsList.addAll(sorted);
    }

    @Override
    public Iterator<Ship> iterator() {
        return shipsList.iterator();
    }
}