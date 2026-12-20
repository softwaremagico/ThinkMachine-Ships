package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WeaponOperationTest {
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
