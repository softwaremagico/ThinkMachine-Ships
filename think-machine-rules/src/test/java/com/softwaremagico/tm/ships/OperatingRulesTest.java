package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class OperatingRulesTest {
    @Test
    public void operatingCalculations() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 4, false, false);
        assertEquals(OperatingRules.evacuationCapacityPerTurn(ship), 20);
        assertEquals(OperatingRules.bestJumpMapBonus(1, 4, 3), 4);
        assertEquals(OperatingRules.bestJumpMapBonus(), 0);
        assertEquals(OperatingRules.overloadedPassengers(ship, 2), 80);
        assertTrue(OperatingRules.canSupportOverloadedPassengers(true, true));
        assertFalse(OperatingRules.canSupportOverloadedPassengers(true, false));
        assertFalse(OperatingRules.canSupportOverloadedPassengers(false, true));
        assertEquals(OperatingRules.nanobotRepairCapacity(new int[] {1, 5, 6}, 1), 1);
        expectThrows(IllegalArgumentException.class, () -> OperatingRules.bestJumpMapBonus(5));
        expectThrows(IllegalArgumentException.class, () -> OperatingRules.nanobotRepairCapacity(new int[] {21}, 1));
    }
}
