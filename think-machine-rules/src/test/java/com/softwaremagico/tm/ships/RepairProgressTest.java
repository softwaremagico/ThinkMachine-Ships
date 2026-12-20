package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class RepairProgressTest {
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
        expectThrows(IllegalArgumentException.class,
                () -> RepairProgress.start(ShipSize.SHUTTLE, CombatRules.Damage.DESTROYED));
    }
}
