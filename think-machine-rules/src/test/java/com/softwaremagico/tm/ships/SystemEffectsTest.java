package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class SystemEffectsTest {
    @Test
    public void systemDamageEffects() {
        assertEquals(SystemEffects.effect(SystemEffects.System.SENSORS, CombatRules.Damage.LIGHT).capacityMultiplier(), 0.5);
        assertEquals(SystemEffects.effect(SystemEffects.System.JUMP_DRIVE, CombatRules.Damage.MEDIUM).capacityMultiplier(), 0.25);
        assertTrue(SystemEffects.effect(SystemEffects.System.ENGINES, CombatRules.Damage.MEDIUM).impulseOnly());
        assertEquals(SystemEffects.effect(SystemEffects.System.MANEUVER_THRUSTERS, CombatRules.Damage.SERIOUS).skillModifier(), -6);
        assertTrue(SystemEffects.effect(SystemEffects.System.LIFE_SUPPORT, CombatRules.Damage.SERIOUS).lifeSupportExpiresAfter24Hours());
        assertEquals(SystemEffects.effect(SystemEffects.System.WEAPON, CombatRules.Damage.MEDIUM).skillModifier(), -6);
        assertTrue(SystemEffects.effect(SystemEffects.System.WEAPON, CombatRules.Damage.DESTROYED).inoperable());
        assertEquals(SystemEffects.shieldVitalityMultiplier(CombatRules.Damage.MEDIUM), 0.5);
    }
}
