package com.softwaremagico.tm.ships;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** Direct comparisons with the manual's printed equipment tables. */
public class EquipmentTablesTest {
    @DataProvider
    public Object[][] sensors() {
        return new Object[][] {
            {EquipmentCatalog.Sensor.RADAR, 4, 5, 1, 1500},
            {EquipmentCatalog.Sensor.LASER_RADAR, 5, 5, 1, 1750},
            {EquipmentCatalog.Sensor.DENSITOMETER, 5, 5, 2, 1750},
            {EquipmentCatalog.Sensor.INFRARED, 5, 7, 2, 2400},
            {EquipmentCatalog.Sensor.EMS, 6, 8, 2, 3600},
            {EquipmentCatalog.Sensor.NEUTRINO, 7, 10, 3, 10000},
            {EquipmentCatalog.Sensor.PSYCHIC, 8, 10, 6, 50000}
        };
    }

    @Test(dataProvider = "sensors")
    public void sensorTable(EquipmentCatalog.Sensor sensor, int tech, int max, int hp, int price) {
        Equipment equipment = sensor.atLevel(max);
        assertEquals(equipment.technologyLevel(), tech);
        assertEquals(equipment.installedHp(), (double) hp);
        assertEquals(equipment.installedPrice(), (double) price);
        expectThrows(IllegalArgumentException.class, () -> sensor.atLevel(max + 1));
    }

    @DataProvider
    public Object[][] shields() {
        return new Object[][] {
            {EquipmentCatalog.Shield.DWARF, 4, 2, 7500, 2, 0, 5},
            {EquipmentCatalog.Shield.VAMBRACE, 5, 6, 15000, 2, 2, 10},
            {EquipmentCatalog.Shield.STANDARD, 6, 12, 30000, 3, 3, 15},
            {EquipmentCatalog.Shield.ASSAULT, 7, 30, 60000, 4, 4, 20},
            {EquipmentCatalog.Shield.BATTLE, 8, 80, 120000, 5, 5, 25}
        };
    }

    @Test(dataProvider = "shields")
    public void shieldTable(EquipmentCatalog.Shield shield, int tech, int hp, int price, int armor,
                            int dice, int vitality) {
        Equipment equipment = shield.equipment(new Ship(ShipSize.TITAN, 8, true, false));
        assertEquals(equipment.technologyLevel(), tech);
        assertEquals(equipment.installedHp(), (double) hp);
        assertEquals(equipment.installedPrice(), (double) price);
        assertEquals(shield.armor(), armor);
        assertEquals(shield.armorDice(), dice);
        assertEquals(shield.vitality(), vitality);
    }
}
