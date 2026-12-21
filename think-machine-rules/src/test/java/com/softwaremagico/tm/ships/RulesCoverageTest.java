package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** Direct tests for the published crew, sensor, navigation and firing formulas. */
public class RulesCoverageTest {
    @Test
    public void crewQualityPayAndAdvancement() {
        assertEquals(CrewRules.Quality.INEXPERIENCED.skill(), 6);
        assertEquals(CrewRules.Quality.NOVICE.skill(), 10);
        assertEquals(CrewRules.Quality.VETERAN.skill(), 12);
        assertEquals(CrewRules.Quality.ELITE.skill(), 14);
        assertEquals(CrewRules.Quality.NOVICE.payMultiplier(), 0.5);
        assertEquals(CrewRules.Quality.VETERAN.payMultiplier(), 1.0);
        assertEquals(CrewRules.Quality.ELITE.payMultiplier(), 2.0);
        expectThrows(IllegalStateException.class, () -> CrewRules.Quality.INEXPERIENCED.payMultiplier());

        assertTrue(CrewRules.Quality.INEXPERIENCED.advances(6));
        assertFalse(CrewRules.Quality.INEXPERIENCED.advances(7));
        assertTrue(CrewRules.Quality.NOVICE.advances(4));
        assertFalse(CrewRules.Quality.NOVICE.advances(5));
        assertTrue(CrewRules.Quality.VETERAN.advances(2));
        assertFalse(CrewRules.Quality.VETERAN.advances(3));
        assertFalse(CrewRules.Quality.ELITE.advances(1));
        assertFalse(CrewRules.Quality.ELITE.advances(20));
        expectThrows(IllegalArgumentException.class, () -> CrewRules.Quality.NOVICE.advances(0));
        expectThrows(IllegalArgumentException.class, () -> CrewRules.Quality.NOVICE.advances(21));

        CrewRules.Requirements transport = CrewRules.minimum(ShipSize.TRANSPORT);
        assertEquals(transport.total(), 20);
        assertEquals(transport.monthlyPay(CrewRules.Quality.NOVICE, 2, false), 226.0);
        assertEquals(transport.monthlyPay(CrewRules.Quality.VETERAN, 2, true), 446.0);
        assertEquals(transport.monthlyPay(CrewRules.Quality.ELITE, 2, true), 786.0);
        expectThrows(IllegalArgumentException.class,
                () -> transport.monthlyPay(CrewRules.Quality.VETERAN, -1, false));
        expectThrows(IllegalStateException.class,
                () -> transport.monthlyPay(CrewRules.Quality.INEXPERIENCED, 0, false));
    }

    @Test
    public void automatedCrewAtEveryTechnologyLevel() {
        assertEquals(CrewRules.minimumAutomatedCrew(20, 4), 15);
        assertEquals(CrewRules.minimumAutomatedCrew(20, 5), 10);
        assertEquals(CrewRules.minimumAutomatedCrew(20, 6), 5);
        assertEquals(CrewRules.minimumAutomatedCrew(20, 7), 2);
        assertEquals(CrewRules.minimumAutomatedCrew(20, 8), 1);
        assertEquals(CrewRules.automatedCrew(20, 5, 4), 15);
        assertEquals(CrewRules.automatedCrew(20, 10, 5), 10);
        assertEquals(CrewRules.automatedCrew(20, 15, 6), 5);
        assertEquals(CrewRules.automatedCrew(20, 18, 7), 2);
        assertEquals(CrewRules.automatedCrew(20, 19, 8), 1);
        assertEquals(CrewRules.automatedCrew(20, 0, 4), 20);
        expectThrows(IllegalArgumentException.class, () -> CrewRules.automatedCrew(20, 16, 4));
        expectThrows(IllegalArgumentException.class, () -> CrewRules.minimumAutomatedCrew(0, 4));
        expectThrows(IllegalArgumentException.class, () -> CrewRules.minimumAutomatedCrew(20, 9));
        assertEquals(CrewRules.automatedRequirements(ShipSize.TRANSPORT, 14, 6),
                new CrewRules.Requirements(1, 1, 0, 4, 0));
        expectThrows(IllegalArgumentException.class,
                () -> CrewRules.automatedRequirements(ShipSize.TRANSPORT, 20, 6));
    }

    @Test
    public void sensorDetectionAndCommunication() {
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.RADAR), -2);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.LASER_RADAR), -1);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.DENSITOMETER), 0);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.INFRARED), 1);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.EMS), 2);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.NEUTRINO), 3);
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.rollModifier(EquipmentCatalog.Sensor.PSYCHIC));

        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.RADAR, false), 1);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.RADAR, true), 3);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.LASER_RADAR, false), 2);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.LASER_RADAR, true), 3);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.DENSITOMETER, false), 3);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.INFRARED, false), 4);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.EMS, false), 5);
        assertEquals(SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.NEUTRINO, false), 5);
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.maxDetectionLevel(EquipmentCatalog.Sensor.PSYCHIC, false));

        assertEquals(SensorRules.weaponLockBonus(false), 1);
        assertEquals(SensorRules.weaponLockBonus(true), 2);
        assertEquals(SensorRules.information(EquipmentCatalog.Sensor.DENSITOMETER, 2, true, 3, 3).orElseThrow(),
                SensorRules.Information.IDENTITY);
        assertEquals(SensorRules.information(EquipmentCatalog.Sensor.DENSITOMETER, 3, true, 3, 3).orElseThrow(),
                SensorRules.Information.ACTIVE_SYSTEMS);
        assertEquals(SensorRules.information(EquipmentCatalog.Sensor.INFRARED, 4, true, 4, 4).orElseThrow(),
                SensorRules.Information.SYSTEM_DETAILS);
        assertEquals(SensorRules.information(EquipmentCatalog.Sensor.EMS, 7, true, 5, 5).orElseThrow(),
                SensorRules.Information.COMPLETE);
        assertTrue(SensorRules.information(EquipmentCatalog.Sensor.EMS, 5, false, 1, 5).isEmpty());
        assertTrue(SensorRules.information(EquipmentCatalog.Sensor.EMS, 5, true, 6, 5).isEmpty());
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.information(EquipmentCatalog.Sensor.EMS, 1, true, -1, 5));
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.communicationRange(EquipmentCatalog.Sensor.RADAR, 5, 0));
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.communicationRange(EquipmentCatalog.Sensor.PSYCHIC, 1, 0));
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.communicationRange(EquipmentCatalog.Sensor.EMS, 5, -1));
    }

    @Test
    public void navigationTransportAndEmergencyRules() {
        assertEquals(NavigationRules.travelDays(10, 20), 5.0);
        assertEquals(NavigationRules.combatNavigationSuccesses(2), 30.0);
        assertEquals(NavigationRules.emergencyMiniJumpSuccesses(), 10);
        assertEquals(NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.CRITICAL_SUCCESS), 12);
        assertEquals(NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.SUCCESS), 10);
        assertEquals(NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.FAILURE), 8);
        expectThrows(IllegalArgumentException.class,
                () -> NavigationRules.adjustedSublightSpeed(10, NavigationRules.NavigationResult.CRITICAL_FAILURE));
        assertEquals(NavigationRules.emergencyJumpHullDamage(5, 10, false), 0);
        assertEquals(NavigationRules.emergencyJumpHullDamage(16, 10, false), 6);
        expectThrows(IllegalArgumentException.class,
                () -> NavigationRules.emergencyJumpHullDamage(10, 10, true));
        expectThrows(IllegalArgumentException.class,
                () -> NavigationRules.emergencyJumpHullDamage(0, 10, false));

        assertEquals(NavigationRules.TransportSize.VEHICLE.jumpPrice(), 100);
        assertEquals(NavigationRules.TransportSize.SHUTTLE.jumpPrice(), 200);
        assertEquals(NavigationRules.TransportSize.FREIGHTER.jumpPrice(), 500);
        assertEquals(NavigationRules.TransportSize.TRANSPORT.jumpPrice(), 1500);
        assertEquals(NavigationRules.TransportSize.HEAVY_FREIGHTER.jumpPrice(), 3000);
        assertEquals(NavigationRules.passengerSublightPrice(3, NavigationRules.Cabin.CARGO), 15.0);
        assertEquals(NavigationRules.passengerSublightPrice(3, NavigationRules.Cabin.SUITE), 120.0);
        assertEquals(NavigationRules.passengerJumpPrice(NavigationRules.Cabin.CABIN), 40.0);
        assertEquals(NavigationRules.messagePrice(1, 2, true, true), 36.0);
        Ship transport = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertEquals(NavigationRules.stationDockingPrice(transport, 2, false), 40.0);
        assertEquals(NavigationRules.stationDockingPrice(transport, 2, true), 160.0);

        assertTrue(SensorRules.canTraceSublight(10, 0));
        assertTrue(SensorRules.canTraceSublight(20, 4));
        assertFalse(SensorRules.canTraceSublight(9, 0));
        assertFalse(SensorRules.canTraceSublight(10, 5));
        assertTrue(SensorRules.canTraceJump(15, 5, false));
        assertFalse(SensorRules.canTraceJump(14, 5, false));
        assertFalse(SensorRules.canTraceJump(15, 5, true));
        assertFalse(SensorRules.canTraceJump(15, 6, false));
        assertEquals(SensorRules.proximityDistance(1), 0.5);
        assertEquals(SensorRules.proximityDistance(20), 10.0);
        expectThrows(IllegalArgumentException.class, () -> SensorRules.proximityDistance(0));
        assertEquals(SensorRules.weaponLockLevel(5, 2), 3);
        assertEquals(SensorRules.weaponLockLevel(2, 5), 0);
        expectThrows(IllegalArgumentException.class, () -> SensorRules.weaponLockLevel(-1, 0));
        assertEquals(SensorRules.tacticalDamageBonus(3), 3);
        expectThrows(IllegalArgumentException.class, () -> SensorRules.tacticalDamageBonus(-1));
    }

    @Test
    public void firingModesRangesAndMitigation() {
        assertEquals(FiringRules.rockets(FiringRules.Mode.SINGLE, 10), new FiringRules.Attack(1, 0, 0));
        assertEquals(FiringRules.rockets(FiringRules.Mode.BURST, 10), new FiringRules.Attack(3, 0, 1));
        assertEquals(FiringRules.rockets(FiringRules.Mode.SALVO, 10), new FiringRules.Attack(6, 0, 3));
        assertEquals(FiringRules.rockets(FiringRules.Mode.FULL, 10), new FiringRules.Attack(10, 0, 6));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.rockets(FiringRules.Mode.SALVO, 5));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.rockets(FiringRules.Mode.FULL, 0));

        assertEquals(FiringRules.missiles(FiringRules.Mode.SINGLE, 10), new FiringRules.Attack(1, 0, 0));
        assertEquals(FiringRules.missiles(FiringRules.Mode.BURST, 10), new FiringRules.Attack(3, 1, 1));
        assertEquals(FiringRules.missiles(FiringRules.Mode.SALVO, 10), new FiringRules.Attack(6, 2, 3));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.missiles(FiringRules.Mode.BURST, 2));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.missiles(FiringRules.Mode.FULL, 10));

        assertEquals(FiringRules.range(Weapon.LIGHT_MESON, 0), new FiringRules.Range(true, 0));
        assertEquals(FiringRules.range(Weapon.LIGHT_MESON, 5), new FiringRules.Range(true, -4));
        assertEquals(FiringRules.range(Weapon.MEDIUM_MESON, 6), new FiringRules.Range(false, 0));
        assertEquals(FiringRules.range(Weapon.HEAVY_PROJECTILE, 5), new FiringRules.Range(true, -4));
        assertEquals(FiringRules.range(Weapon.TORPEDO_LAUNCHER, 5), new FiringRules.Range(true, -4));
        assertEquals(FiringRules.range(Weapon.EMP_TORPEDO_LAUNCHER, 5), new FiringRules.Range(true, -4));
        assertEquals(FiringRules.range(Weapon.LIGHT_LASER, 5), new FiringRules.Range(false, 0));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.range(Weapon.LIGHT_LASER, -1));

        assertEquals(FiringRules.aimedShotModifier(CombatRules.Location.HULL), -2);
        assertEquals(FiringRules.aimedShotModifier(CombatRules.Location.ENGINES), -6);
        assertEquals(FiringRules.antiArmorProtection(4), 2);
        assertEquals(FiringRules.antiArmorProtection(5), 3);
        expectThrows(IllegalArgumentException.class, () -> FiringRules.antiArmorProtection(-1));
        assertEquals(FiringRules.defensiveBeamModifier(true, true), 2);
        assertEquals(FiringRules.defensiveBeamModifier(true, false), -3);
        assertEquals(FiringRules.defensiveBeamModifier(false, true), -3);

        assertEquals(FiringRules.laserDamageModifier(FiringRules.LaserEnvironment.CLEAR), 0);
        assertEquals(FiringRules.laserDamageModifier(FiringRules.LaserEnvironment.DUST_CLOUD), -1);
        assertEquals(FiringRules.laserDamageModifier(FiringRules.LaserEnvironment.NEBULA), -3);
        assertEquals(FiringRules.repeatingBlaster(FiringRules.RepeatingBlasterMode.SINGLE),
                new FiringRules.BlasterAttack(0, 0, true));
        assertEquals(FiringRules.repeatingBlaster(FiringRules.RepeatingBlasterMode.BURST),
                new FiringRules.BlasterAttack(-1, 1, true));
        assertEquals(FiringRules.repeatingBlaster(FiringRules.RepeatingBlasterMode.LONG_BURST),
                new FiringRules.BlasterAttack(-2, 3, false));
        assertTrue(FiringRules.rechargeCapacitor(1));
        assertTrue(FiringRules.rechargeCapacitor(14));
        assertFalse(FiringRules.rechargeCapacitor(15));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.rechargeCapacitor(0));
        assertEquals(FiringRules.electromagneticTorpedoSystemHits(true, true), 8);
        assertEquals(FiringRules.electromagneticTorpedoSystemHits(true, false), 5);
        assertEquals(FiringRules.electromagneticTorpedoSystemHits(false, true), 0);
        assertEquals(FiringRules.ballisticBurstAmmunition(), 100);
    }
}
