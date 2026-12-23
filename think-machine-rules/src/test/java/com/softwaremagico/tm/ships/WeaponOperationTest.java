package com.softwaremagico.tm.ships;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static com.softwaremagico.tm.ships.Weapon.*;
import static com.softwaremagico.tm.ships.WeaponOperation.Attribute.*;
import static org.testng.Assert.*;

public class WeaponOperationTest {
    @DataProvider
    public Object[][] armamentTable() {
        return new Object[][] {
            // Weapon, attribute, hit modifier, damage, magazine, cadence, price, tech, HP.
            {LIGHT_BALLISTIC, DEXTERITY, 0, 2, 500, "3A", 1000, 4, 1.0},
            {MEDIUM_BALLISTIC, DEXTERITY, 0, 3, 400, "3A", 1500, 4, 1.0},
            {HEAVY_BALLISTIC, DEXTERITY, 0, 4, 300, "3A", 2000, 4, 1.0},
            {ANTI_ARMOR_BLASTER, DEXTERITY, 1, 6, 0, "1", 5000, 6, 3.0},
            {ANTI_PERSONNEL_BLASTER, DEXTERITY, 0, 9, 0, "2", 1000, 5, 0.5},
            {LIGHT_BLASTER, DEXTERITY, 1, 5, 0, "1", 3000, 6, 1.0},
            {MEDIUM_BLASTER, DEXTERITY, 1, 6, 0, "1", 5000, 6, 2.0},
            {HEAVY_BLASTER, DEXTERITY, 0, 7, 0, "1", 7500, 6, 3.0},
            {REPEATING_BLASTER, DEXTERITY, 0, 5, 0, "3A", 6000, 6, 3.0},
            {LIGHT_MESON, INTELLIGENCE, -1, 12, 0, "1", 20000, 7, 10.0},
            {MEDIUM_MESON, INTELLIGENCE, -2, 15, 0, "1/2", 30000, 7, 15.0},
            {HEAVY_MESON, INTELLIGENCE, -2, 20, 0, "1/3", 50000, 7, 20.0},
            {LIGHT_PLASMA, DEXTERITY, 1, 14, 0, "1", 50000, 8, 4.0},
            {MEDIUM_PLASMA, DEXTERITY, 1, 18, 0, "1/2", 100000, 8, 8.0},
            {HEAVY_PLASMA, INTELLIGENCE, 1, 24, 0, "1/3", 150000, 8, 12.0},
            {LIGHT_PROJECTILE, DEXTERITY, -1, 6, 12, "2", 1000, 4, 2.0},
            {MEDIUM_PROJECTILE, DEXTERITY, -2, 8, 8, "1", 2000, 4, 4.0},
            {HEAVY_PROJECTILE, DEXTERITY, -3, 10, 4, "1/2", 4000, 5, 6.0},
            {ROCKET_LAUNCHER, DEXTERITY, 0, 5, 24, "3A", 2000, 4, 2.0},
            {TORPEDO_LAUNCHER, INTELLIGENCE, -2, 15, 2, "1", 6000, 5, 3.0},
            {EMP_TORPEDO_LAUNCHER, INTELLIGENCE, -2, 6, 2, "1", 8000, 7, 3.0},
            {LIGHT_LASER, DEXTERITY, 1, 3, 0, "2", 1000, 5, 1.0},
            {MEDIUM_LASER, DEXTERITY, 1, 4, 0, "2", 2000, 5, 1.0},
            {HEAVY_LASER, DEXTERITY, 1, 5, 0, "2", 3000, 5, 2.0},
            {DEFENSIVE_BEAM, INTELLIGENCE, 2, 8, 0, "1", 8000, 7, 4.0},
            {LARGE_DEFENSIVE_BEAM, INTELLIGENCE, 2, 10, 0, "1/2", 10000, 7, 6.0},
            {SINGLE_MISSILE_SYSTEM, NOT_APPLICABLE, 0, 0, 1, "1", 500, 4, 0.5},
            {MULTIPLE_MISSILE_SYSTEM, NOT_APPLICABLE, 0, 0, 12, "3A", 4000, 4, 3.0},
            {ROTARY_MISSILE_SYSTEM, NOT_APPLICABLE, 0, 0, 6, "1", 2000, 4, 2.0}
        };
    }

    @Test(dataProvider = "armamentTable")
    public void publishedArmamentRow(Weapon weapon, WeaponOperation.Attribute attribute, int hitModifier,
                                    int damage, int magazine, String cadence, int price, int tech, double hp) {
        Equipment equipment = weapon.equipment(false, false);
        assertEquals(WeaponOperation.attribute(weapon), attribute);
        assertEquals(weapon.difficultyModifier(), hitModifier);
        assertEquals(weapon.damageDice(), damage);
        assertEquals(weapon.ammunition(), magazine);
        WeaponOperation.Rate rate = WeaponOperation.rate(weapon);
        String actualCadence = rate.shots() + (rate.turns() == 1 ? "" : "/" + rate.turns())
                + (rate.automatic() ? "A" : "");
        assertEquals(actualCadence, cadence);
        assertEquals(equipment.price(), (double) price);
        assertEquals(equipment.technologyLevel(), tech);
        assertEquals(equipment.hp(), hp);
    }

    @Test
    public void tableValues() {
        assertEquals(WeaponOperation.attribute(Weapon.HEAVY_PLASMA), WeaponOperation.Attribute.INTELLIGENCE);
        assertEquals(WeaponOperation.attribute(Weapon.LIGHT_LASER), WeaponOperation.Attribute.DEXTERITY);
        assertEquals(WeaponOperation.attribute(Weapon.SINGLE_MISSILE_SYSTEM), WeaponOperation.Attribute.NOT_APPLICABLE);
        assertEquals(WeaponOperation.rate(Weapon.HEAVY_MESON), new WeaponOperation.Rate(1, 3, false));
        assertEquals(WeaponOperation.rate(Weapon.LIGHT_BALLISTIC), new WeaponOperation.Rate(3, 1, true));
        assertEquals(WeaponOperation.rate(Weapon.LIGHT_LASER), new WeaponOperation.Rate(2, 1, false));
        assertEquals(WeaponOperation.minimumCrew(Weapon.HEAVY_MESON), 16);
        assertEquals(WeaponOperation.minimumCrew(Weapon.HEAVY_PLASMA), 5);
        assertEquals(WeaponOperation.minimumCrew(Weapon.LIGHT_LASER), 1);
    }
}
