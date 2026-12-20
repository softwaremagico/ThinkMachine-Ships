package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class SystemDamageStateTest {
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
