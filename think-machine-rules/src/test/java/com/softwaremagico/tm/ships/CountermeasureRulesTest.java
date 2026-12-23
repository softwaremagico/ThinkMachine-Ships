package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class CountermeasureRulesTest {
    @Test
    public void decoysSpendAUseAndAffectOnlyMissilesAndTorpedoesThatTurn() {
        CountermeasureRules.DecoyRelease release = CountermeasureRules.releaseDecoy(10, 4, 3);
        assertEquals(release.remainingUses(), 9);
        assertEquals(release.modifierAgainst(4, true), -3);
        assertEquals(release.modifierAgainst(4, false), 0);
        assertEquals(release.modifierAgainst(5, true), 0);
        assertEquals(CountermeasureRules.releaseDecoy(1, 4, 0).remainingUses(), 0);
        expectThrows(IllegalArgumentException.class, () -> CountermeasureRules.releaseDecoy(0, 4, 3));
    }

    @Test
    public void ecmAndDecoys() {
        assertEquals(CountermeasureRules.ecmSensorModifier(3), -3);
        assertEquals(CountermeasureRules.ecmMissileHitModifier(6), -6);
        assertEquals(CountermeasureRules.ecmCommunicationRangeAu(4), 4);
        assertEquals(CountermeasureRules.ecmSensorModifier(8), -8);
        assertEquals(CountermeasureRules.ecmMissileHitModifier(8), -8);
        assertEquals(CountermeasureRules.ecmCommunicationRangeAu(8), 8);
        assertEquals(CountermeasureRules.decoyUses(2), 20);
        assertEquals(CountermeasureRules.decoyMissileHitModifier(3), -3);
        expectThrows(IllegalArgumentException.class, () -> CountermeasureRules.ecmSensorModifier(9));
        expectThrows(IllegalArgumentException.class, () -> CountermeasureRules.decoyUses(-1));
    }
}
