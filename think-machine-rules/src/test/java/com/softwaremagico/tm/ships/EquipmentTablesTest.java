package com.softwaremagico.tm.ships;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** Direct comparisons with the manual's printed equipment tables. */
public class EquipmentTablesTest {
    @DataProvider
    public Object[][] armor() {
        return new Object[][] {
            {EquipmentCatalog.Armor.LIGHT, 2, 0, 4, 1, 500},
            {EquipmentCatalog.Armor.REINFORCED, 2, 2, 5, 2, 1000},
            {EquipmentCatalog.Armor.COMBAT, 3, 3, 6, 4, 2000},
            {EquipmentCatalog.Armor.ASSAULT, 4, 4, 7, 6, 4000},
            {EquipmentCatalog.Armor.BATTLE, 5, 5, 8, 10, 8000}
        };
    }

    @Test(dataProvider = "armor")
    public void publishedArmorRow(EquipmentCatalog.Armor armor, int fixed, int dice, int technology,
                                  int hpPerDm, int pricePerDm) {
        Ship military = new Ship(ShipSize.TRANSPORT, 8, true, false);
        Ship civilian = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment equipment = armor.equipment(military);
        assertEquals(armor.armor(), fixed);
        assertEquals(armor.armorDice(), dice);
        assertEquals(equipment.technologyLevel(), technology);
        assertEquals(equipment.hp(), 4.0 * hpPerDm);
        assertEquals(equipment.price(), 4.0 * pricePerDm);
        if (technology > 6) {
            expectThrows(IllegalArgumentException.class, () -> armor.equipment(civilian));
        } else {
            assertEquals(armor.equipment(civilian), equipment);
        }
    }

    @DataProvider
    public Object[][] missilesAndBombs() {
        return new Object[][] {
            {Missile.SPARROW, 5, 4, 7, 250, 1, false},
            {Missile.COMET, 5, 2, 9, 250, 1, false},
            {Missile.EAGLE, 5, 0, 11, 300, 1, false},
            {Missile.SWARM, 5, 4, 5, 400, 4, false},
            {Missile.ATMOSPHERIC_BOMB, 4, -4, 14, 150, 1, true},
            {Missile.CLUSTER_BOMB, 4, -2, 10, 150, 1, true},
            {Missile.PLASMA_BOMB, 6, -4, 20, 300, 1, true}
        };
    }

    @Test(dataProvider = "missilesAndBombs")
    public void publishedOrdnanceRow(Missile round, int tech, int modifier, int damage, int price,
                                     int hits, boolean bomb) {
        assertEquals(round.technologyLevel(), tech);
        assertEquals(round.difficultyModifier(false, false), modifier);
        assertEquals(round.damageDice(), damage);
        assertEquals(round.price(false), price);
        assertEquals(round.hits(), hits);
        assertEquals(round.bomb(), bomb);
        if (bomb) {
            expectThrows(IllegalArgumentException.class, () -> round.price(true));
        } else {
            assertEquals(round.price(true), price * 2);
            assertEquals(round.difficultyModifier(true, true), modifier + 1);
        }
    }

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
