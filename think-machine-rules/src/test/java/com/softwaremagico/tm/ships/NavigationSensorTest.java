package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class NavigationSensorTest {
    @Test
    public void establishAndDisruptWeaponLock() {
        EquipmentCatalog.Sensor radar = EquipmentCatalog.Sensor.RADAR;
        assertEquals(SensorRules.acquireWeaponLock(radar, 4, 4, 5, 0), 3);
        assertEquals(SensorRules.acquireWeaponLock(radar, 4, 4, 2, 1), 1);
        assertEquals(SensorRules.acquireWeaponLock(radar, 4, 4, 2, 2), 0);
        assertEquals(SensorRules.acquireWeaponLock(radar, 4, 4, 1, 0), 0);
        assertEquals(SensorRules.acquireWeaponLock(radar, 4, 4.1, 5, 0), 0);
    }

    @Test
    public void proximityScanRetriesAtHalfRangeThenVisualRange() {
        assertFalse(SensorRules.canRetryProximityScan(8, 4.1, 1));
        assertTrue(SensorRules.canRetryProximityScan(8, 4, 1));
        assertFalse(SensorRules.canRetryProximityScan(8, 2, 2));
        assertTrue(SensorRules.canRetryProximityScan(8, 1, 2));
        assertFalse(SensorRules.canRetryProximityScan(8, 1, 3));
    }

    @Test
    public void publishedTravelTablePreservesItsPrintedValues() {
        assertEquals(NavigationRules.publishedTravelDays(1, 2), 5.0);
        assertEquals(NavigationRules.publishedTravelDays(4, 6), 6.6);
        assertEquals(NavigationRules.publishedTravelDays(9, 6), 14.9);
        assertEquals(NavigationRules.publishedTravelDays(10, 28), 3.5);
        for (int days = 1; days <= 10; days++) {
            assertEquals(NavigationRules.publishedTravelDays(days, 10), (double) days);
        }
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.publishedTravelDays(11, 10));
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.publishedTravelDays(1, 9));
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.publishedTravelDays(1, 30));
    }

    @Test
    public void courierPricesAndDeliveryTimes() {
        assertEquals(NavigationRules.messagePrice(2, 3, NavigationRules.MessageDelivery.LETTER), 10.0);
        assertEquals(NavigationRules.messagePrice(2, 3, NavigationRules.MessageDelivery.SMALL_PACKAGE), 20.0);
        assertEquals(NavigationRules.messagePrice(2, 3, NavigationRules.MessageDelivery.RADIO_DATA), 30.0);
        assertEquals(NavigationRules.messageDays(2, 3, NavigationRules.MessageDelivery.LETTER), 10.0);
        assertEquals(NavigationRules.messageDays(2, 3, NavigationRules.MessageDelivery.SMALL_PACKAGE), 20.0);
        assertEquals(NavigationRules.messageDays(2, 3, NavigationRules.MessageDelivery.RADIO_DATA), 2.5);
    }

    @Test
    public void tacticalScanBonusExpiresAfterTheFirstTurn() {
        assertEquals(SensorRules.tacticalDamageBonus(3, 1), 3);
        assertEquals(SensorRules.tacticalDamageBonus(3, 2), 0);
        org.testng.Assert.expectThrows(IllegalArgumentException.class, () -> SensorRules.tacticalDamageBonus(3, 0));
    }

    @Test
    public void tacticalScanAttemptConsumesBothBattleLimits() {
        java.util.Map<String, String> attempts = new java.util.HashMap<>();
        assertFalse(SensorRules.tryTacticalScan(attempts, "A", "B", false));
        assertTrue(SensorRules.tryTacticalScan(attempts, "A", "B", true));
        assertFalse(SensorRules.tryTacticalScan(attempts, "A", "C", true));
        assertFalse(SensorRules.tryTacticalScan(attempts, "C", "B", true));
        assertTrue(SensorRules.tryTacticalScan(attempts, "C", "A", true));
        assertFalse(SensorRules.visualIdentification(-1));
    }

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
        assertEquals(NavigationRules.resolveEmergencyJump(10, 10, false),
                new NavigationRules.EmergencyJump(NavigationRules.EmergencyJumpOutcome.SUCCESS, 0));
        assertEquals(NavigationRules.resolveEmergencyJump(16, 10, false),
                new NavigationRules.EmergencyJump(NavigationRules.EmergencyJumpOutcome.FAILURE, 6));
        assertEquals(NavigationRules.resolveEmergencyJump(20, 10, true),
                new NavigationRules.EmergencyJump(NavigationRules.EmergencyJumpOutcome.DESTROYED, 0));
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.emergencyJumpHullDamage(20, 10, true));
        assertEquals(NavigationRules.passageContractCoveredDays(4, 1, NavigationRules.Cabin.DORMITORY), 3);
        assertEquals(NavigationRules.passageContractCoveredDays(4, 1, NavigationRules.Cabin.SUITE), 0);
        assertTrue(NavigationRules.passageContractCoversJump(4, NavigationRules.Cabin.DORMITORY));
        assertFalse(NavigationRules.passageContractCoversJump(4, NavigationRules.Cabin.CABIN));
        assertEquals(NavigationRules.navicomRouteCapacity(1), 1);
        assertEquals(NavigationRules.navicomRouteCapacity(4), 4);
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.navicomRouteCapacity(5));
        assertEquals(NavigationRules.forceEngines(10, true), new NavigationRules.ForcedEngines(12, false, false));
        assertEquals(NavigationRules.forceEngines(10, false), new NavigationRules.ForcedEngines(10, true, true));
    }

    @Test
    public void scanAndTracking() {
        assertTrue(SensorRules.canPsychicScan(10, 10, true, true));
        assertFalse(SensorRules.canPsychicScan(10, 10.1, true, true));
        assertFalse(SensorRules.canPsychicScan(10, 1, false, true));
        assertFalse(SensorRules.canPsychicScan(10, 1, true, false));
        expectThrows(IllegalArgumentException.class, () -> SensorRules.canPsychicScan(11, 1, true, true));
        assertTrue(SensorRules.identifiesIndividualShip(1, 4));
        assertFalse(SensorRules.identifiesIndividualShip(1, 3));
        assertFalse(SensorRules.identifiesIndividualShip(1.1, 4));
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
        assertTrue(SensorRules.canTransmit(true, false));
        assertFalse(SensorRules.canTransmit(true, true));
        assertFalse(SensorRules.canTransmit(false, false));
        assertTrue(SensorRules.canAct(false));
        assertFalse(SensorRules.canAct(true));
        assertEquals(SensorRules.communicationRange(EquipmentCatalog.Sensor.LASER_RADAR, 5, 1), 1.5);
        assertEquals(SensorRules.communicationRange(EquipmentCatalog.Sensor.EMS, 4, 5), 0.0);
        assertEquals(SensorRules.proximityDistance(5), 2.5);
        assertEquals(SensorRules.weaponLockLevel(2, 3), 0);
        assertEquals(SensorRules.tacticalDamageBonus(4), 4);
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.communicationRange(EquipmentCatalog.Sensor.RADAR, 4, 0));
    }
}
