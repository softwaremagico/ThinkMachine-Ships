package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class RepairProgressTest {
    @Test
    public void hullRepairUsesThePublishedColumnsAndStaffingLimits() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 5, false, false);
        assertEquals(CombatRules.hullRepairSuccesses(ship.size(), false), 25);
        assertEquals(CombatRules.hullRepairSuccesses(ship.size(), true), 50);
        assertEquals(CombatRules.repairRollsPerHour(ship, false, 4, false), 4);
        assertEquals(CombatRules.repairRollsPerHour(ship, true, 8, false), 8);
        assertEquals(CombatRules.repairRollsPerHour(ship, true, 8, true), 1);
        assertEquals(CombatRules.repairRollsPerHour(ship, true, 0, true), 0);
        expectThrows(IllegalArgumentException.class, () -> CombatRules.repairRollsPerHour(ship, false, 5, false));
    }

    @Test
    public void sustainedRepairsAndInterruption() {
        RepairProgress start = RepairProgress.start(ShipSize.TRANSPORT, CombatRules.Damage.MEDIUM);
        assertEquals(start.requiredSuccesses(), 50);
        assertEquals(start.requiredPatches(), 4);
        RepairProgress partial = start.work(10, true);
        assertEquals(partial.successes(), 20);
        assertEquals(partial.interrupted().successes(), 0);
        assertFalse(partial.complete());
        expectThrows(IllegalStateException.class, () -> partial.finish(4));
        RepairProgress completed = partial.work(40, false);
        assertEquals(completed.successes(), 50);
        expectThrows(IllegalStateException.class, () -> completed.finish(3));
        assertEquals(completed.finish(4), CombatRules.Damage.LIGHT);
        expectThrows(IllegalStateException.class, () -> completed.finish(3, false, 2));
        assertEquals(completed.finish(4, false, 2), CombatRules.Damage.LIGHT);
        expectThrows(IllegalArgumentException.class,
                () -> RepairProgress.start(ShipSize.SHUTTLE, CombatRules.Damage.DESTROYED));
    }
}
