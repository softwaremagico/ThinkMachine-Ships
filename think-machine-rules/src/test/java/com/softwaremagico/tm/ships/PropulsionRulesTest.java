package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class PropulsionRulesTest {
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
