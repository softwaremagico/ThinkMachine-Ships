package com.softwaremagico.tm.ships;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/** Regression tests against the published hull, crew and repair tables. */
public class ManualTablesTest {
    @DataProvider
    public Object[][] hulls() {
        return new Object[][] {
            {ShipSize.SHUTTLE, 1, 0, 6, 1, 0, 12, 20000, 0, new int[] {10, 12, 15, 18, 24}},
            {ShipSize.FREIGHTER, 2, 4, 10, 20, -2, 10, 80000, 0, new int[] {24, 30, 35, 45, 60}},
            {ShipSize.TRANSPORT, 20, 20, 15, 50, -4, 8, 500000, 1, new int[] {80, 100, 120, 150, 200}},
            {ShipSize.HEAVY_FREIGHTER, 50, 50, 25, 100, -6, 6, 1000000, 2, new int[] {150, 180, 210, 270, 360}},
            {ShipSize.LINER, 150, 150, 40, 300, -8, 4, 6000000, 3, new int[] {240, 300, 360, 450, 600}},
            {ShipSize.TITAN, 500, 500, 100, 800, -10, 2, 12000000, 4, new int[] {800, 1000, 1200, 1500, 2000}}
        };
    }

    @Test(dataProvider = "hulls")
    public void hullTable(ShipSize size, int crew, int passengers, int vitality, int cargo, int maneuver,
                          int speed, int price, int hitModifier, int[] hp) {
        Ship ship = new Ship(size, 5, false, false);
        assertEquals(ship.crew(), crew);
        assertEquals(ship.passengers(), (double) passengers);
        assertEquals(ship.vitality(), (double) vitality);
        assertEquals(ship.cargo(), (double) cargo);
        assertEquals(ship.maneuver(), maneuver);
        assertEquals(ship.speedPercent(), speed);
        assertEquals(ship.basePrice(), (double) price);
        assertEquals(ship.hitModifier(), hitModifier);
        for (int i = 0; i < hp.length; i++) {
            assertEquals(size.hpAt(i + 4), hp[i]);
        }
        assertEquals(CrewRules.minimum(size).total(), crew);
    }

    @DataProvider
    public Object[][] repairs() {
        return new Object[][] {
            {ShipSize.SHUTTLE, new int[] {5, 10, 25, 30}},
            {ShipSize.FREIGHTER, new int[] {10, 25, 50, 60}},
            {ShipSize.TRANSPORT, new int[] {25, 50, 100, 150}},
            {ShipSize.HEAVY_FREIGHTER, new int[] {50, 100, 200, 300}},
            {ShipSize.LINER, new int[] {100, 200, 400, 600}},
            {ShipSize.TITAN, new int[] {200, 400, 800, 1200}}
        };
    }

    @Test(dataProvider = "repairs")
    public void repairTable(ShipSize size, int[] expected) {
        for (CombatRules.Repair repair : CombatRules.Repair.values()) {
            assertEquals(CombatRules.repairSuccesses(size, repair), expected[repair.ordinal()]);
        }
    }
}
