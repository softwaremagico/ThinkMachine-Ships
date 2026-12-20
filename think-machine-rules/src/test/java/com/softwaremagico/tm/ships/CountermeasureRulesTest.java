package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class CountermeasureRulesTest {
    @Test
    public void ecmAndDecoys() {
        assertEquals(CountermeasureRules.ecmSensorModifier(3), -3);
        assertEquals(CountermeasureRules.ecmMissileHitModifier(6), -6);
        assertEquals(CountermeasureRules.ecmCommunicationRangeAu(4), 4);
        assertEquals(CountermeasureRules.decoyUses(2), 20);
        assertEquals(CountermeasureRules.decoyMissileHitModifier(3), -3);
        expectThrows(IllegalArgumentException.class, () -> CountermeasureRules.ecmSensorModifier(7));
        expectThrows(IllegalArgumentException.class, () -> CountermeasureRules.decoyUses(-1));
    }
}
