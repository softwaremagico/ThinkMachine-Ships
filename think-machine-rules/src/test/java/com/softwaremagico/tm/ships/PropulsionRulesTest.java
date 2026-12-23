package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class PropulsionRulesTest {
    @Test
    public void afterburnerConsumesOneChargeAndEndsAfterSixRoundsOrOnAFumble() {
        PropulsionRules.AfterburnerState active = new PropulsionRules.AfterburnerState(1, 0, false).ignite();
        assertEquals(active.charges(), 0);
        for (int round = 0; round < 6; round++) {
            assertEquals(active.maneuverBonus(), 2);
            active = active.endRound(false);
        }
        assertEquals(active.maneuverBonus(), 0);
        assertFalse(active.enginesDisabled());
        expectThrows(IllegalStateException.class, active::ignite);
        PropulsionRules.AfterburnerState failed = new PropulsionRules.AfterburnerState(2, 0, false)
                .ignite().endRound(true);
        assertTrue(failed.enginesDisabled());
        assertEquals(failed.maneuverBonus(), 0);
        expectThrows(IllegalStateException.class, failed::ignite);
    }

    @Test
    public void jetsCannotRestartDuringASceneAndDamagePersists() {
        PropulsionRules.JetState ready = new PropulsionRules.JetState(0, false, false);
        PropulsionRules.JetState first = ready.fire(false, null);
        assertEquals(first.infraredDetectionBonus(), 1);
        assertEquals(first.incomingMissileHitBonus(), 1);
        assertEquals(first.stop().infraredDetectionBonus(), 0);
        expectThrows(IllegalStateException.class, () -> first.stop().fire(false, null));
        assertEquals(first.stop().nextScene().fire(false, null), first);
        PropulsionRules.JetState third = first.fire(false, null).fire(false, null);
        assertTrue(third.fire(false, 13).firing());
        PropulsionRules.JetState broken = third.fire(false, 14);
        assertTrue(broken.damaged());
        assertFalse(broken.firing());
        assertEquals(broken.incomingMissileHitBonus(), 0);
        expectThrows(IllegalStateException.class, () -> broken.nextScene().fire(false, null));
        assertTrue(ready.fire(true, null).damaged());
    }

    @Test
    public void jetAndAfterburnerLimits() {
        assertTrue(PropulsionRules.jetsSurvive(3, false, null));
        assertTrue(PropulsionRules.jetsSurvive(4, false, 13));
        assertFalse(PropulsionRules.jetsSurvive(4, false, 14));
        assertFalse(PropulsionRules.jetsSurvive(1, true, null));
        expectThrows(IllegalArgumentException.class, () -> PropulsionRules.jetsSurvive(4, false, null));
        assertEquals(PropulsionRules.afterburnerUses(true), 20);
        assertEquals(PropulsionRules.afterburnerUses(false), 10);
        assertTrue(PropulsionRules.afterburnerDisablesEngines(true));
        assertFalse(PropulsionRules.afterburnerDisablesEngines(false));
    }
}
