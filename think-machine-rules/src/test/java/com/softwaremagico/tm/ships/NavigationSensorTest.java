package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class NavigationSensorTest {
    @Test
    public void navigationAndCosts() {
        assertEquals(NavigationRules.travelDays(4, 8), 5.0);
        assertEquals(NavigationRules.combatNavigationSuccesses(2), 30.0);
        assertEquals(NavigationRules.passengerSublightPrice(3, NavigationRules.Cabin.SUITE), 120.0);
        assertEquals(NavigationRules.passengerJumpPrice(NavigationRules.Cabin.CARGO), 10.0);
        assertEquals(NavigationRules.TransportSize.FREIGHTER.sublightPrice(2), 500.0);
        assertEquals(NavigationRules.stationDockingPrice(new Ship(ShipSize.TRANSPORT, 4, false, false), 2, true), 160.0);
        assertEquals(NavigationRules.messagePrice(2, 3, false, false), 10.0);
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.travelDays(1, 0));
        assertEquals(NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.CRITICAL_SUCCESS), 12);
        assertEquals(NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.FAILURE), 8);
        assertEquals(NavigationRules.emergencyJumpHullDamage(16, 10, false), 6);
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.emergencyJumpHullDamage(20, 10, true));
        assertEquals(NavigationRules.passageContractCoveredDays(4, 1, NavigationRules.Cabin.DORMITORY), 3);
        assertEquals(NavigationRules.passageContractCoveredDays(4, 1, NavigationRules.Cabin.SUITE), 0);
        assertTrue(NavigationRules.passageContractCoversJump(4, NavigationRules.Cabin.DORMITORY));
        assertFalse(NavigationRules.passageContractCoversJump(4, NavigationRules.Cabin.CABIN));
    }

    @Test
    public void scanAndTracking() {
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.RADAR), -2);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.RADAR, true), 3);
        assertEquals(SensorRules.information(EquipmentCatalog.Sensor.RADAR, 5, true, 3, 5).orElseThrow(),
                SensorRules.Information.GENERAL_CHARACTERISTICS);
        assertTrue(SensorRules.information(EquipmentCatalog.Sensor.RADAR, 5, true, 6, 5).isEmpty());
        assertTrue(SensorRules.canTraceSublight(10, 4));
        assertFalse(SensorRules.canTraceSublight(10, 5));
        assertFalse(SensorRules.canTraceJump(15, 5, true));
        assertTrue(SensorRules.canTraceJump(15, 5, false));
    }

    @Test
    public void communicationAndLock() {
        assertEquals(SensorRules.communicationRange(EquipmentCatalog.Sensor.LASER_RADAR, 5, 1), 1.5);
        assertEquals(SensorRules.communicationRange(EquipmentCatalog.Sensor.EMS, 4, 5), 0.0);
        assertEquals(SensorRules.proximityDistance(5), 2.5);
        assertEquals(SensorRules.weaponLockLevel(2, 3), 0);
        assertEquals(SensorRules.tacticalDamageBonus(4), 4);
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.communicationRange(EquipmentCatalog.Sensor.RADAR, 4, 0));
    }
}
