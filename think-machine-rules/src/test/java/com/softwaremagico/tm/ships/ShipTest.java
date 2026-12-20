package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import java.util.Map;

import static com.softwaremagico.tm.ships.Shipyard.Category;
import static org.testng.Assert.*;

public class ShipTest {
    @Test
    public void baseHullAndTechnology() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertEquals(ship.crew(), 20);
        assertEquals(ship.hp(), 120.0);
        assertEquals(ship.basePrice(), 750000.0);
        assertEquals(ship.airlocks(), 4);
        assertEquals(ship.jumpFuelCost(), 400);
        assertEquals(ship.maneuver(), -4);
    }

    @Test
    public void militaryStationModifiers() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, true, true);
        assertEquals(ship.passengers(), 4.0);
        assertEquals(ship.cargo(), 10.0);
        assertEquals(ship.vitality(), 13.0);
        assertEquals(ship.hp(), 45.0);
        assertEquals(ship.basePrice(), 120000.0);
        assertEquals(ship.armor(), 2);
        assertEquals(ship.hitModifier(), 1);
        assertEquals(ship.speedPercent(), 0);
        expectThrows(IllegalStateException.class, ship::maneuver);
    }

    @Test
    public void allHpTablesAndTechnologyValidation() {
        assertEquals(ShipSize.SHUTTLE.hpAt(4), 10);
        assertEquals(ShipSize.FREIGHTER.hpAt(6), 35);
        assertEquals(ShipSize.TRANSPORT.hpAt(8), 200);
        assertEquals(ShipSize.HEAVY_FREIGHTER.hpAt(7), 270);
        assertEquals(ShipSize.LINER.hpAt(5), 300);
        assertEquals(ShipSize.TITAN.hpAt(8), 2000);
        expectThrows(IllegalArgumentException.class, () -> new Ship(ShipSize.SHUTTLE, 3, false, false));
    }

    @Test
    public void shipyardConstructionAndRepairs() {
        Shipyard yard = new Shipyard(false, 8, Map.of(
                Category.CONSTRUCTION, 6, Category.SENSORS, 4,
                Category.LIFE_SUPPORT, 4, Category.PROPULSION, 4, Category.WEAPONS, 5));
        Ship ship = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertTrue(yard.canBuild(ship));
        assertFalse(yard.canBuild(new Ship(ShipSize.TRANSPORT, 6, true, false)));
        assertFalse(yard.canBuild(new Ship(ShipSize.TRANSPORT, 7, false, false)));
        assertEquals(yard.constructionDays(ship, 40), 72.0);
        assertTrue(yard.canInstall(Category.WEAPONS, 5));
        assertFalse(yard.canInstall(Category.WEAPONS, 6));
        assertTrue(yard.canRepair(Category.WEAPONS, 6));
        assertFalse(yard.canRepair(Category.WEAPONS, 7));
        expectThrows(IllegalArgumentException.class, () -> yard.constructionDays(ship, Double.NaN));
    }
}
