package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WeaponAmmunitionTest {
    @Test
    public void rotaryMagazineSelectsLoadedRoundsAndBombsNeedAtmosphereOrTractorAssist() {
        java.util.List<Missile> rounds = java.util.List.of(Missile.COMET, Missile.PLASMA_BOMB, Missile.SWARM);
        MissileMagazine rotary = new MissileMagazine(Weapon.ROTARY_MISSILE_SYSTEM, false, rounds);
        expectThrows(IllegalStateException.class, () -> rotary.launch(1, false, false));
        MissileMagazine.Launch bomb = rotary.launch(1, true, false);
        assertEquals(bomb.round(), Missile.PLASMA_BOMB);
        assertEquals(bomb.round().firingSkill(), Missile.Skill.AFI);
        assertEquals(bomb.remaining().rounds(), java.util.List.of(Missile.COMET, Missile.SWARM));
        assertEquals(rotary.launch(1, false, true), bomb);
        assertEquals(rotary.launch(0, false, false).round().firingSkill(), Missile.Skill.GUNNERY);
        MissileMagazine multiple = new MissileMagazine(Weapon.MULTIPLE_MISSILE_SYSTEM, false, rounds);
        expectThrows(IllegalArgumentException.class, () -> multiple.launch(1, true, false));
        expectThrows(IllegalArgumentException.class, () -> new MissileMagazine(Weapon.SINGLE_MISSILE_SYSTEM, false, rounds));
    }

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
