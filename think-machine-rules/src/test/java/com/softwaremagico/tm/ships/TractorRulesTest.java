package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class TractorRulesTest {
    @Test
    public void targetingAndTow() {
        Ship target = new Ship(ShipSize.TRANSPORT, 4, false, false);
        assertFalse(TractorRules.canTarget(3, target));
        assertTrue(TractorRules.canTarget(4, target));
        assertEquals(TractorRules.maneuverPenalty(6, target), -2);
        assertFalse(TractorRules.canTow(target, 8, false));
        assertTrue(TractorRules.canTow(target, 9, false));
        assertFalse(TractorRules.canTow(target, 9, true));
        assertTrue(TractorRules.immobilized(-11));
        assertFalse(TractorRules.immobilized(-10));
        assertEquals(TractorRules.collisionDiceAdjustment(5), 2.5);
    }
}
