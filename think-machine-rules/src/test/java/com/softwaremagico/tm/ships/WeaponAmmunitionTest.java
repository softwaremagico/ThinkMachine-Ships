package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WeaponAmmunitionTest {
    @Test
    public void extraCapacityAndCosts() {
        assertEquals(Weapon.LIGHT_PROJECTILE.ammunitionCapacity(true), 18.0);
        assertEquals(Weapon.SINGLE_MISSILE_SYSTEM.ammunitionCapacity(true), 1.5);
        assertEquals(Weapon.LIGHT_BALLISTIC.ammunitionUnitPrice().orElseThrow(), 5);
        assertEquals(Weapon.ROCKET_LAUNCHER.ammunitionUnitPrice().orElseThrow(), 50);
        assertEquals(Weapon.TORPEDO_LAUNCHER.ammunitionUnitPrice().orElseThrow(), 500);
        assertEquals(Weapon.EMP_TORPEDO_LAUNCHER.ammunitionUnitPrice().orElseThrow(), 2000);
        assertTrue(Weapon.LIGHT_PROJECTILE.ammunitionUnitPrice().isEmpty());
        expectThrows(IllegalArgumentException.class, () -> Weapon.LIGHT_LASER.ammunitionCapacity(true));
    }
}
