package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class MonitorHullTest {
    @Test
    public void publishedFigures() {
        int[] hp = {2400, 3000, 3600, 4500, 6000};
        for (int tech = 4; tech <= 8; tech++) {
            assertEquals(new MonitorHull(tech, false).hp(), (double) hp[tech - 4]);
        }
        MonitorHull station = new MonitorHull(5, true);
        assertEquals(station.crew(), 3000);
        assertEquals(station.passengers(), 6000);
        assertEquals(station.hp(), 4500.0);
        assertEquals(station.basePrice(), 200000000.0);
        expectThrows(IllegalArgumentException.class, () -> new MonitorHull(9, false));
    }
}
