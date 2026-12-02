package com.lab3.test;

import com.lab3.model.Ship;
import com.lab3.model.ShipFactory;
import com.lab3.service.CryptoAndArchive;
import com.lab3.service.DataManager;
import com.lab3.service.ShipCollection;
import com.lab3.model.builder.CargoShipBuilder;
import com.lab3.model.builder.ShipDirector;
import com.lab3.model.builder.TankerBuilder;
import com.lab3.service.DataFileManager;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;


public class LabTests {

    @Test
    public void shipToStringContainsFields() {
        Ship ship = new Ship(1, "Танкер", "Волга", 5000, 12, LocalDate.of(2020, 1, 1), 1000);
        String s = ship.toString();
        assertTrue(s.contains("Танкер"));
        assertTrue(s.contains("Волга"));
        assertTrue(s.contains("5000"));
    }

    @Test
    public void validateInvalidDataReturnsFalse() {
        String[] bad = { "abc", "Танкер", "Модель", "-5", "10", "2020-01-01", "100" };
        Ship[] out = new Ship[1];
        assertFalse(DataManager.validateAndParse(bad, out));
        assertNull(out[0]);
    }

    @Test
    public void collectionAddUpdateRemove() {
        ShipCollection c = new ShipCollection();
        c.add(new Ship(1, "Тип", "Модель", 100, 10, LocalDate.now(), 500));
        assertEquals(1, c.getShipsList().size());
        assertEquals("Модель", c.getShipsMap().get(1).getModel());

        c.update(new Ship(1, "Тип2", "Модель2", 200, 20, LocalDate.now(), 600));
        assertEquals("Модель2", c.getShipsMap().get(1).getModel());

        c.remove(1);
        assertTrue(c.getShipsList().isEmpty());
        assertTrue(c.getShipsMap().isEmpty());
    }

    @Test
    public void sortByFieldAscending() {
        ShipCollection c = new ShipCollection();
        c.add(new Ship(1, "A", "M1", 100, 10, LocalDate.now(), 500));
        c.add(new Ship(2, "B", "M2", 200, 20, LocalDate.now(), 100));
        c.add(new Ship(3, "C", "M3", 300, 30, LocalDate.now(), 300));

        c.sortByField("price", true);
        assertEquals(100, c.getShipsList().get(0).getPrice());
        assertEquals(500, c.getShipsList().get(2).getPrice());
    }

    @Test
    public void xorEncryptDecryptReturnsOriginal() {
        String original = "Секретные данные";
        String key = "Key123";
        String enc = CryptoAndArchive.xorEncryptDecrypt(original, key);
        String dec = CryptoAndArchive.xorEncryptDecrypt(enc, key);
        assertNotEquals(original, enc);
        assertEquals(original, dec);
    }

    @Test
    public void factoryCreatesShip() {
        Ship s = ShipFactory.createShip(7, "Танкер", "Модель", 100, 10, LocalDate.now(), 500);
        assertEquals(7, s.getId());
        assertEquals("Танкер", s.getType());
    }

    @Test
    public void testSingletonSameInstance() {
        DataFileManager a = DataFileManager.getInstance();
        DataFileManager b = DataFileManager.getInstance();
        assertSame(a, b, "Singleton должен возвращать один и тот же экземпляр");
    }

    @Test
    public void testBuilderTanker() {
        ShipDirector director = new ShipDirector(new TankerBuilder());
        Ship ship = director.construct(10, "Волгонефть", 5000, 12, "2010-05-15", 1500000);

        assertEquals("Танкер", ship.getType());
        assertEquals("Волгонефть", ship.getModel());
        assertEquals(5000, ship.getEnginePower());
        assertEquals(12, ship.getMaxSpeed());
        assertEquals(1500000, ship.getPrice());
    }

    @Test
    public void testBuilderCargoShip() {
        ShipDirector director = new ShipDirector(new CargoShipBuilder());
        Ship ship = director.construct(11, "Балтика", 3000, 15, "2015-08-20", 2000000);

        assertEquals("Сухогруз", ship.getType());
        assertEquals("Балтика", ship.getModel());
        assertEquals(15, ship.getMaxSpeed());
    }
}