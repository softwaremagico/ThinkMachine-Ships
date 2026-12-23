package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class SystemDamageStateTest {
    @Test
    public void thresholdsUseHullDmCargoCapacityOrInstalledWeaponHp() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 5, false, false);
        Equipment weapon = Weapon.HEAVY_PROJECTILE.equipment(true, false).miniaturized();
        ShipDesign design = new ShipDesign(ship, java.util.List.of(weapon,
                ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 1).equipment()));
        SystemDamageState sensors = SystemDamageState.forSystem(design, SystemEffects.System.SENSORS);
        assertEquals(sensors.hit(15).grade(), CombatRules.Damage.SERIOUS);
        assertEquals(sensors.hit(16).grade(), CombatRules.Damage.DESTROYED);
        assertEquals(SystemDamageState.forSystem(design, SystemEffects.System.CARGO).threshold(), 60.0);
        assertEquals(SystemDamageState.forWeapon(weapon).threshold(), 4.0);
    }

    @Test
    public void accumulatedDamageRepairAndReplacement() {
        SystemDamageState system = new SystemDamageState(4, 0).hit(3);
        assertEquals(system.grade(), CombatRules.Damage.INTACT);
        system = system.hit(6);
        assertEquals(system.grade(), CombatRules.Damage.MEDIUM);
        system = system.repairOneGrade();
        assertEquals(system.damage(), 5.0);
        assertEquals(system.grade(), CombatRules.Damage.LIGHT);
        SystemDamageState destroyed = system.hit(11);
        assertEquals(destroyed.grade(), CombatRules.Damage.DESTROYED);
        expectThrows(IllegalStateException.class, destroyed::repairOneGrade);
        assertEquals(destroyed.replace().grade(), CombatRules.Damage.INTACT);
    }

    @Test
    public void fractionalWeaponThreshold() {
        SystemDamageState weapon = new SystemDamageState(0.5, 0).hit(1.5);
        assertEquals(weapon.grade(), CombatRules.Damage.SERIOUS);
        assertEquals(weapon.repairOneGrade().grade(), CombatRules.Damage.MEDIUM);
        expectThrows(IllegalArgumentException.class, () -> weapon.hit(-1));
    }
}
