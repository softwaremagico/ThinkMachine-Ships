package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

/** Tests for rules added after the initial catalogue and formula audit. */
public class AdditionalRulesTest {
    @Test
    public void criticalVitalityLevels() {
        assertEquals(CriticalVitality.CRITICAL.penalty(), -10);
        assertEquals(CriticalVitality.SERIOUS.penalty(), -6);
        assertEquals(CriticalVitality.LIGHT.penalty(), -3);
        assertEquals(CriticalVitality.MINOR.penalty(), -1);
        assertEquals(CriticalVitality.NORMAL.actionPenalty(), 0);
        assertEquals(CriticalVitality.CRITICAL.actionPenalty(), -10);
        assertEquals(CriticalVitality.forRemainingVitality(5), CriticalVitality.NORMAL);
        assertEquals(CriticalVitality.forRemainingVitality(4), CriticalVitality.MINOR);
        assertEquals(CriticalVitality.forRemainingVitality(3), CriticalVitality.LIGHT);
        assertEquals(CriticalVitality.forRemainingVitality(2), CriticalVitality.SERIOUS);
        assertEquals(CriticalVitality.forRemainingVitality(1), CriticalVitality.CRITICAL);
        assertEquals(CriticalVitality.forRemainingVitality(0), CriticalVitality.CRITICAL);
        assertEquals(CriticalVitality.forDamage(6, 0), CriticalVitality.NORMAL);
        assertEquals(CriticalVitality.forDamage(6, 2), CriticalVitality.MINOR);
        assertEquals(CriticalVitality.forDamage(6, 3), CriticalVitality.LIGHT);
        assertEquals(CriticalVitality.forDamage(6, 4), CriticalVitality.SERIOUS);
        assertEquals(CriticalVitality.forDamage(6, 5), CriticalVitality.CRITICAL);
        assertEquals(CriticalVitality.forDamage(6, 6), CriticalVitality.CRITICAL);
        assertEquals(CriticalVitality.forDamage(15, 12), CriticalVitality.LIGHT);
        expectThrows(IllegalArgumentException.class, () -> CriticalVitality.forRemainingVitality(-1));
        expectThrows(IllegalArgumentException.class, () -> CriticalVitality.forDamage(0, 1));
    }

    @Test
    public void antiFrictionGelAndExplosives() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 6, false, false);
        Equipment gel = EquipmentCatalog.antiFrictionGel(ship);
        assertEquals(gel.hp(), 0);
        assertEquals(gel.price(), 2000.0);
        assertEquals(EquipmentCatalog.sternAntiFrictionGel().hp(), 0.0);
        assertEquals(EquipmentCatalog.sternAntiFrictionGel().price(), 1000.0);
        assertEquals(AntiFrictionGel.PHYSICAL.defenseDice(), 2);
        assertEquals(AntiFrictionGel.ENERGY.defenseDice(), 1);
        assertEquals(AntiFrictionGel.DURATION_WEEKS, 2);
        assertEquals(Explosives.quantumDetonatorAverageDamage(4, 0), 336);
        assertEquals(Explosives.quantumDetonatorDamageDice(4, 60), 47L);
        assertEquals(Explosives.quantumDetonatorAverageDamage(4, 60), 329);
        assertEquals(Explosives.quantumDetonatorAverageDamage(4, 2880), 0);
        assertTrue(Explosives.quantumDetonatorActivates(13));
        assertFalse(Explosives.quantumDetonatorActivates(14));
        assertEquals(Explosives.hullElectrificationAverageDamage(true), 14);
        assertEquals(Explosives.hullElectrificationAverageDamage(false), 70);
        expectThrows(IllegalArgumentException.class, () -> Explosives.quantumDetonatorActivates(21));
    }

    @Test
    public void shieldCalibration() {
        assertEquals(ShieldState.calibrate(0, false).resistanceBonus(), 0);
        expectThrows(IllegalArgumentException.class, () -> ShieldState.calibrate(0, true));
        assertEquals(ShieldState.calibrate(3, false).resistanceBonus(), 1);
        assertEquals(ShieldState.calibrate(3, true).resistanceBonus(), 2);
        assertEquals(ShieldState.calibratedResistance(EquipmentCatalog.Shield.STANDARD,
                ShieldState.calibrate(1, false)), 4);
        expectThrows(IllegalArgumentException.class, () -> ShieldState.calibrate(-1, false));
        ShieldState.TurnCalibration calibration = new ShieldState.TurnCalibration(1, new ShieldState.Calibration(0))
                .afterHit(1, 3, false).afterHit(1, 1, true);
        assertEquals(calibration.atTurn(1).resistanceBonus(), 3);
        assertEquals(calibration.atTurn(2).resistanceBonus(), 0);
        assertEquals(calibration.afterHit(2, 1, false).atTurn(2).resistanceBonus(), 1);
    }

    @Test
    public void evasionPursuitAndKamikaze() {
        assertEquals(CombatRules.evasionPenalty(3), -3);
        expectThrows(IllegalArgumentException.class, () -> CombatRules.evasionPenalty(-1));
        assertEquals(CombatRules.pursuitDistanceChange(2, true), -1);
        assertEquals(CombatRules.pursuitDistanceChange(2, false), 1);
        assertEquals(CombatRules.pursuitDistanceChange(0, true), 0);
        CombatRules.RamDamage ram = CombatRules.ram(
                new Ship(ShipSize.SHUTTLE, 5, false, false),
                new Ship(ShipSize.FREIGHTER, 5, false, false), 3, 1, 2, false, true, 0);
        assertTrue(ram.attackerDestroyed());
        assertEquals(ram.target(), 14.0);
    }

    @Test
    public void damageEffectsForCargoAndComputers() {
        assertEquals(SystemEffects.effect(SystemEffects.System.CARGO, CombatRules.Damage.SERIOUS).skillModifier(), 0);
        expectThrows(UnsupportedOperationException.class,
                () -> SystemEffects.effect(SystemEffects.System.COMPUTERS, CombatRules.Damage.LIGHT));
        assertEquals(SystemEffects.effect(SystemEffects.System.BRIDGE, CombatRules.Damage.SERIOUS).skillModifier(), -6);
        assertFalse(SystemEffects.effect(SystemEffects.System.BRIDGE, CombatRules.Damage.SERIOUS).inoperable());
        assertTrue(SystemEffects.effect(SystemEffects.System.COMPUTERS, CombatRules.Damage.DESTROYED).inoperable());
    }

    @Test
    public void repairToolsAndHullPatches() {
        RepairProgress progress = RepairProgress.start(ShipSize.TRANSPORT, CombatRules.Damage.LIGHT);
        assertEquals(progress.work(10, false).successes(), 10);
        assertEquals(RepairProgress.toolDifficultyModifier(false), -6);
        assertEquals(RepairProgress.toolDifficultyModifier(true), 0);
        assertEquals(progress.work(10, false, false).successes(), 10);
        assertEquals(progress.requiredPatches(true, 1), 0);
        assertEquals(progress.requiredPatches(true, 2), 0);
        RepairProgress repaired = progress.work(10, false).work(20, false);
        assertEquals(repaired.finish(0, true, 2), CombatRules.Damage.INTACT);
        assertEquals(CombatRules.repairPatches(CombatRules.Damage.MEDIUM,
                ShipSize.TRANSPORT.damageModifier()), 4);
    }

    @Test
    public void sensorDistanceSilenceAndSurprise() {
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.EMS, 2.9), 0);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.EMS, 3), -1);
        assertEquals(SensorRules.rollModifier(EquipmentCatalog.Sensor.EMS, 0, 2,
                SensorRules.silentMovementModifier()), -4);
        assertEquals(SensorRules.silentMovementModifier(), -4);
        assertEquals(SensorRules.SILENT_MOVEMENT_HOURS, 24);
        assertTrue(SensorRules.visualIdentification(1));
        assertTrue(SensorRules.surpriseAttack(false, 1));
        assertFalse(SensorRules.surpriseAttack(true, 1));
        assertFalse(SensorRules.surpriseAttack(false, 2));
        expectThrows(IllegalArgumentException.class,
                () -> SensorRules.rollModifier(EquipmentCatalog.Sensor.RADAR, -1));
    }

    @Test
    public void cloakingFieldsAndTorpedoes() {
        assertTrue(CamouflageRules.missileDetonatesImmediately());
        assertFalse(CamouflageRules.weaponEffective(false));
        assertTrue(CamouflageRules.weaponEffective(true));
        assertEquals(CamouflageRules.weaponOutcome(Weapon.HEAVY_PROJECTILE), CamouflageRules.WeaponOutcome.EFFECTIVE);
        assertEquals(CamouflageRules.weaponOutcome(Weapon.HEAVY_LASER), CamouflageRules.WeaponOutcome.INEFFECTIVE);
        assertEquals(CamouflageRules.weaponOutcome(Weapon.EMP_TORPEDO_LAUNCHER),
                CamouflageRules.WeaponOutcome.DETONATES_ON_LAUNCH);
        assertEquals(CamouflageRules.weaponOutcome(Missile.SPARROW), CamouflageRules.WeaponOutcome.DETONATES_ON_LAUNCH);
        assertEquals(CamouflageRules.weaponOutcome(Missile.PLASMA_BOMB), CamouflageRules.WeaponOutcome.INEFFECTIVE);
        assertEquals(CamouflageRules.visualToHitPenalty(true, 2), -4);
        assertEquals(CamouflageRules.visualToHitPenalty(false, 3), 0);
        assertEquals(CamouflageRules.maneuverPenalty(CloakingField.TEMPORAL), -1);
        assertEquals(CamouflageRules.maneuverPenalty(CloakingField.SPECTRAL), 0);
        assertTrue(CamouflageRules.temporalFieldAllowsHit(13));
        assertFalse(CamouflageRules.temporalFieldAllowsHit(14));
        expectThrows(IllegalArgumentException.class, () -> CamouflageRules.temporalFieldAllowsHit(0));
        assertFalse(CamouflageRules.canCombine(true, true));
        assertTrue(CamouflageRules.canCombine(true, false));
        expectThrows(IllegalArgumentException.class, () -> CamouflageRules.visualToHitPenalty(true, 4));
        assertEquals(TorpedoRules.standard(), new TorpedoRules.Attack(0, 0, true, false));
        assertEquals(TorpedoRules.pointBlank(), new TorpedoRules.Attack(2, 8, false, false));
    }

    @Test
    public void minefieldImpactsAndDetection() {
        Minefield field = new Minefield(5, 4);
        assertEquals(field.ammunitionUsed(), 20);
        assertEquals(field.remainingAmmunition(Minefield.magazineCapacity(0)), 0L);
        assertEquals(field.remainingAmmunition(Minefield.magazineCapacity(1)), 10L);
        expectThrows(IllegalArgumentException.class, () -> field.remainingAmmunition(19));
        assertEquals(field.damageDicePerHit(), 8);
        assertEquals(field.detectionSuccessesRequired(), 3);
        assertEquals(field.detectionModifier(), 4);
        assertFalse(Minefield.canBeDetectedBy(EquipmentCatalog.Sensor.RADAR));
        assertFalse(Minefield.canBeDetectedBy(EquipmentCatalog.Sensor.PSYCHIC));
        assertTrue(Minefield.canBeDetectedBy(EquipmentCatalog.Sensor.DENSITOMETER));
        assertEquals(field.reduceDensity().density(), 3);
        assertTrue(field.hits(5));
        assertEquals(field.impactHits(5, 1), 1);
        assertEquals(field.impactHits(1, 3), 3);
        assertEquals(field.impactHits(20, 3), 0);
        assertEquals(field.impactHits(6, 3), 0);
        expectThrows(IllegalArgumentException.class, () -> field.hits(0));
    }

    @Test
    public void probeBuoyAndEcmStatistics() {
        assertEquals(RemoteSystems.PROBE.vitality(), 1);
        assertEquals(RemoteSystems.PROBE.armor(), 1);
        assertEquals(RemoteSystems.PROBE.minimumRangeAu(), 10);
        assertEquals(RemoteSystems.PROBE.maximumRangeAu(), 20);
        assertEquals(RemoteSystems.PROBE_SPEED_PERCENT, 20);
        assertEquals(RemoteSystems.LAUNCHER_CAPACITY, 1);
        assertEquals(RemoteSystems.probeDetectionLevel(EquipmentCatalog.Sensor.INFRARED), 4);
        assertTrue(RemoteSystems.canRelay(20, 20, 1));
        assertFalse(RemoteSystems.canRelay(19, 20.1));
        expectThrows(IllegalArgumentException.class, () -> RemoteSystems.canRelay(-1));
        assertEquals(RemoteSystems.BUOY.vitality(), 2);
        assertEquals(RemoteSystems.BUOY.armor(), 2);
        assertEquals(RemoteSystems.BUOY.rangeAu(), 20);
        assertEquals(RemoteSystems.STANDARD_SUPPLY_WEEKS, 2);
        assertTrue(RemoteSystems.ecmDetectable());
        assertEquals(StandardCosts.probe(500, 20, true), 1100);
        assertEquals(StandardCosts.buoy(500), 800);
    }

    @Test
    public void civilianWeaponLimitCanBeValidated() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        ShipDesign armed = new ShipDesign(shuttle,
                java.util.List.of(Weapon.LIGHT_BALLISTIC.equipment(false, false)));
        armed.validateWeaponLimit(ShipDesign.WeaponLimitBasis.PRICE);
        armed.validateWeaponLimit(ShipDesign.WeaponLimitBasis.HULL_HP);
        ShipDesign meson = new ShipDesign(shuttle,
                java.util.List.of(Weapon.LIGHT_MESON.equipment(false, false)));
        expectThrows(IllegalArgumentException.class,
                () -> meson.validateWeaponLimit(ShipDesign.WeaponLimitBasis.PRICE));
        expectThrows(IllegalArgumentException.class,
                () -> meson.validateWeaponLimit(ShipDesign.WeaponLimitBasis.HULL_HP));
    }

    @Test
    public void specialWeaponRules() {
        assertEquals(FiringRules.ballisticAntiArmorBulletPrice(10), 20.0);
        assertEquals(FiringRules.antiPersonnelDamage(9, false), 9);
        assertEquals(FiringRules.antiPersonnelDamage(9, true), 3);
        assertEquals(FiringRules.mesonSurfaceFireInterval(Weapon.LIGHT_MESON), 1);
        assertEquals(FiringRules.mesonSurfaceFireInterval(Weapon.MEDIUM_MESON), 4);
        assertEquals(FiringRules.mesonSurfaceFireInterval(Weapon.HEAVY_MESON), 6);
        assertEquals(FiringRules.guidedMissilePrice(250), 500.0);
        assertEquals(FiringRules.guidedMissileHitBonus(true), 1);
        assertEquals(FiringRules.guidedMissileHitBonus(false), 0);
        assertEquals(FiringRules.ballisticSweepRange(2), 40.0);
        expectThrows(IllegalArgumentException.class, () -> FiringRules.mesonSurfaceFireInterval(Weapon.LIGHT_LASER));
    }

    @Test
    public void tractorBeamAndGelIntegration() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 5, false, false);
        assertTrue(TractorRules.canTarget(2, shuttle));
        assertFalse(TractorRules.canTarget(1, new Ship(ShipSize.TRANSPORT, 5, false, false)));
        assertTrue(TractorRules.canAim(0));
        assertFalse(TractorRules.canAim(1));
        assertTrue(TractorRules.canPushIntoBay(2, shuttle, Bay.Size.FREIGHTER, true));
        assertFalse(TractorRules.canPushIntoBay(2, shuttle, Bay.Size.FREIGHTER, false));
        assertEquals(TractorRules.towedSpeedPercent(10), 5.0);
        assertEquals(TractorRules.towedSpeedPercent(9), 4.5);
        assertFalse(TractorRules.canPushIntoBay(12, new Ship(ShipSize.LINER, 5, false, false),
                Bay.Size.HEAVY_FREIGHTER, true));
        assertEquals(CombatRules.antiFrictionArmorDice(true), 2);
        assertEquals(CombatRules.antiFrictionArmorDice(false), 1);
    }

    @Test
    public void tacticalScanMorseAndRecoveryDetails() {
        java.util.Set<String> scanned = new java.util.HashSet<>();
        assertTrue(SensorRules.canTacticalScan(scanned, "Avispero"));
        assertFalse(SensorRules.canTacticalScan(scanned, "Avispero"));
        assertTrue(SensorRules.canTacticalScan(scanned, "Other"));
        assertTrue(SensorRules.canUseMorse(true, true));
        assertFalse(SensorRules.canUseMorse(false, true));
        assertEquals(RecoveryRules.patchFor(SystemEffects.System.ENGINES), RecoveryRules.Patch.HIGH_TECH);
        assertEquals(RecoveryRules.patchFor(SystemEffects.System.SENSORS), RecoveryRules.Patch.ELECTRONICS);
        assertEquals(RecoveryRules.patchFor(SystemEffects.System.CARGO), RecoveryRules.Patch.MECHANICS);
        assertEquals(RecoveryRules.cannibalizedPatches(CombatRules.Damage.SERIOUS), 3);
        assertTrue(RecoveryRules.criticalPointsRepaired(CombatRules.Damage.SERIOUS, CombatRules.Damage.MEDIUM));
        assertFalse(RecoveryRules.criticalPointsRepaired(CombatRules.Damage.MEDIUM, CombatRules.Damage.LIGHT));
        expectThrows(IllegalArgumentException.class,
                () -> RecoveryRules.cannibalizedPatches(CombatRules.Damage.DESTROYED));
        expectThrows(IllegalArgumentException.class, () -> SensorRules.weaponLockLevel(1, 0));
    }

    @Test
    public void finalDesignCapabilities() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, false, false);
        ShipDesign design = new ShipDesign(ship, java.util.List.of(
                EquipmentCatalog.improvedEngines(ship, 1),
                EquipmentCatalog.maneuverJets(ship, 1),
                EquipmentCatalog.propulsionJets(ship, 1),
                EquipmentCatalog.afterburner(ship, 5, false, 0),
                EquipmentCatalog.jumpDrive(ship, 1),
                EquipmentCatalog.extendedSupplies(ship, 1)));
        assertEquals(design.maneuverability(false, false), -1);
        assertEquals(design.maneuverability(true, true), 2);
        assertEquals(design.speedPercent(), 12);
        assertEquals(design.jumpCount(), 1);
        assertEquals(design.supplyWeeks(), 4);
        assertEquals(design.vitality(), 10.0);
        assertEquals(design.remainingVitality(7), 3.0);
        assertEquals(design.criticalVitality(5), CriticalVitality.NORMAL);
        assertEquals(design.criticalVitality(6), CriticalVitality.MINOR);
        assertEquals(design.criticalVitality(7), CriticalVitality.LIGHT);
        assertEquals(design.criticalVitality(8), CriticalVitality.SERIOUS);
        assertEquals(design.criticalVitality(9), CriticalVitality.CRITICAL);
        assertEquals(design.criticalVitality(10), CriticalVitality.CRITICAL);
        assertEquals(PropulsionRules.afterburnerUses(false), 10);
        assertEquals(PropulsionRules.afterburnerUses(true, 2), 40);
        assertEquals(new ShipDesign(ship, java.util.List.of()).supplyWeeks(), 2);
    }

    @Test
    public void passengerSpaceEvacuationAndNavigationBonuses() {
        assertEquals(OperatingRules.overloadedPassengers(new Ship(ShipSize.FREIGHTER, 5, false, false)), 400.0);
        assertEquals(OperatingRules.overloadedPassengers(new Ship(ShipSize.FREIGHTER, 5, true, false)), 100.0);
        assertEquals(OperatingRules.overloadedPassengers(new Ship(ShipSize.FREIGHTER, 5, true, true)), 200.0);
        assertEquals(OperatingRules.evacuationAssaults(new Ship(ShipSize.FREIGHTER, 5, false, false)), 0);
        assertEquals(OperatingRules.evacuationAssaults(new Ship(ShipSize.TRANSPORT, 5, false, false)), 4);
        assertEquals(EscapePod.BEACON_RANGE_DTJ, 0.25);
        assertTrue(EscapePod.beaconInterruptsSublight(true, 0.25));
        assertFalse(EscapePod.beaconInterruptsSublight(true, 0.26));
        assertFalse(EscapePod.beaconInterruptsSublight(false, 0.1));
        assertEquals(NavigationRules.navigationBonus(new int[] {2, 4}, 0, false, false), 4);
        assertEquals(NavigationRules.navigationBonus(new int[] {2, 4}, 2, false, false), 6);
        assertEquals(NavigationRules.navigationBonus(new int[] {2, 4}, 2, true, false), 2);
        assertEquals(NavigationRules.navigationBonus(new int[] {2, 4}, 2, false, true), 2);
        expectThrows(IllegalArgumentException.class,
                () -> NavigationRules.navigationBonus(new int[] {5}, 0, false, false));
    }

    @Test
    public void atmosphereWaterAndEmergencyDirection() {
        assertEquals(EnvironmentRules.atmosphericPilotingPenalty(false, false), -6);
        assertEquals(EnvironmentRules.atmosphericPilotingPenalty(true, false), 0);
        assertEquals(EnvironmentRules.atmosphericPilotingPenalty(false, true), -6);
        assertTrue(EnvironmentRules.canOperateOnWater(
                new Ship(ShipSize.FREIGHTER, 5, false, false), true));
        Ship destroyer = new Ship(ShipSize.HEAVY_FREIGHTER, 5, true, false);
        assertTrue(EnvironmentRules.canOperateOnWater(destroyer, true));
        assertTrue(EnvironmentRules.canNavigateOnWater(destroyer, true, true));
        assertFalse(EnvironmentRules.canNavigateOnWater(destroyer, true, false));
        assertFalse(EnvironmentRules.canNavigateOnWater(destroyer, false, true));
        assertFalse(EnvironmentRules.canOperateOnWater(
                new Ship(ShipSize.LINER, 6, false, false), true));
        assertFalse(EnvironmentRules.propulsionJetsUsableInAtmosphere());
        assertTrue(NavigationRules.dockingProvidesProtection());
        assertFalse(NavigationRules.dockingRequiresOwnLifeSupport(true));
        assertTrue(NavigationRules.dockingRequiresOwnLifeSupport(false));
    }

    @Test
    public void pursuitDodgeAndForcedEnginesInCombat() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, false, false);
        Ship station = new Ship(ShipSize.FREIGHTER, 5, false, true);
        assertTrue(CombatRules.winsPursuit(ship, false, 1, station, false, 5));
        assertFalse(CombatRules.winsPursuit(station, false, 5, ship, false, 1));
        assertFalse(CombatRules.winsPursuit(ship, true, 5, ship, false, 1));
        assertTrue(CombatRules.winsPursuit(ship, false, 1, ship, true, 5));
        assertFalse(CombatRules.winsPursuit(ship, false, 3, ship, false, 3));
        assertEquals(CombatRules.pursuitVictoryPoints(2, 3), 5);
        assertTrue(CombatRules.enginesDisabledByFumble(true));
        assertFalse(CombatRules.enginesDisabledByFumble(false));
        assertTrue(CombatRules.dodgeSucceeds(4, 3));
        assertFalse(CombatRules.dodgeSucceeds(3, 3));
        expectThrows(IllegalArgumentException.class, () -> CombatRules.dodgeSucceeds(-1, 0));
    }

    @Test
    public void gunnersDerivedFromInstalledWeapons() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, false, false);
        ShipDesign design = new ShipDesign(ship, java.util.List.of(
                Weapon.LIGHT_MESON.equipment(false, false),
                Weapon.LIGHT_BALLISTIC.equipment(false, false)));
        assertEquals(CrewRules.gunners(design), 5);
        assertEquals(CrewRules.gunners(new ShipDesign(ship, java.util.List.of())), 0);
        assertEquals(CrewRules.DECKHAND_GUNNERY_SKILL, 8);
        assertEquals(CrewRules.CAPTAIN_MONTHLY_SUPPLEMENT, 50);
        assertEquals(CrewRules.CAPTAIN_INITIATIVE_SKILL,
                "Intelligence + Military (Military Tactics)");
    }

    @Test
    public void mixedCrewAndAutomationRestrictions() {
        assertFalse(CrewRules.canOperate(5, 2));
        assertTrue(CrewRules.canOperate(5, 3));
        assertEquals(CrewRules.staffingEffect(5, 3, CrewRules.Quality.VETERAN, false),
                new CrewRules.StaffingEffect(CrewRules.Quality.NOVICE, 0));
        assertEquals(CrewRules.staffingEffect(2, 1, CrewRules.Quality.VETERAN, true),
                new CrewRules.StaffingEffect(CrewRules.Quality.VETERAN, -4));
        assertEquals(CrewRules.staffingEffect(2, 2, CrewRules.Quality.VETERAN, true),
                new CrewRules.StaffingEffect(CrewRules.Quality.VETERAN, 0));
        assertEquals(CrewRules.averageQuality(CrewRules.Quality.NOVICE, CrewRules.Quality.VETERAN),
                CrewRules.Quality.VETERAN);
        assertEquals(CrewRules.averageQuality(CrewRules.Quality.INEXPERIENCED, CrewRules.Quality.NOVICE),
                CrewRules.Quality.NOVICE);
        assertEquals(CrewRules.halfCrewPenalty(CrewRules.Quality.VETERAN), -1);
        assertEquals(CrewRules.halfCrewPenalty(CrewRules.Quality.INEXPERIENCED), -4);
        assertTrue(AutomationRules.forbiddenByChurch(AutomationRules.System.AUTO_GUNNER, 5));
        assertTrue(AutomationRules.forbiddenByChurch(AutomationRules.System.COMBAT_PILOT, 6));
        assertFalse(AutomationRules.forbiddenByChurch(AutomationRules.System.MAPPER, 5));
        assertFalse(AutomationRules.forbiddenByChurch(AutomationRules.System.AUTO_GUNNER, 4));
        assertFalse(AutomationRules.usable(AutomationRules.System.AUTO_GUNNER, false));
        assertTrue(AutomationRules.usable(AutomationRules.System.AUTO_GUNNER, true));
        assertTrue(AutomationRules.usable(AutomationRules.System.AUTOPILOT, false));
        assertTrue(AutomationRules.usable(AutomationRules.System.AUTOPILOT, true));
        assertTrue(AutomationRules.manualOverrideAlwaysAvailable());
        assertEquals(AutomationCatalog.mapper(5, 0).price(), 2000.0);
        assertEquals(AutomationCatalog.mapper(5, 3).price(), 2600.0);
        assertEquals(AutomationCatalog.mapper(5, 3).hp(), 1.0);
        expectThrows(IllegalArgumentException.class, () -> AutomationCatalog.mapper(5, -1));
    }

    @Test
    public void stealthAndCloakingIntegration() {
        assertEquals(SensorRules.cloakingModifier(EquipmentCatalog.Sensor.RADAR, CloakingField.SPECTRAL, 2), -6);
        assertEquals(SensorRules.cloakingModifier(EquipmentCatalog.Sensor.NEUTRINO, CloakingField.SPECTRAL, 2), 0);
        assertEquals(SensorRules.cloakingModifier(EquipmentCatalog.Sensor.EMS, CloakingField.GRAVITIC, 1), -3);
        assertEquals(SensorRules.stealthHullModifier(EquipmentCatalog.Sensor.INFRARED,
                StealthHull.LOW_SIGNATURE_COATING, 2), -2);
        assertEquals(SensorRules.stealthHullModifier(EquipmentCatalog.Sensor.EMS,
                StealthHull.LOW_SIGNATURE_COATING, 2), 0);
        assertEquals(SensorRules.detectionModifier(EquipmentCatalog.Sensor.EMS, 2, 1,
                CloakingField.GRAVITIC, 1, StealthHull.SIGNATURE_REDUCTION, 1, -4), -9);
        assertEquals(SensorRules.proximityRetrialDistance(10), 5.0);
        expectThrows(IllegalArgumentException.class, () -> SensorRules.cloakingModifier(
                EquipmentCatalog.Sensor.PSYCHIC, CloakingField.SPECTRAL, 1));
        ShieldState shielded = ShieldState.charged(EquipmentCatalog.Shield.STANDARD);
        assertTrue(shielded.active(CloakingField.GRAVITIC, 1));
        assertEquals(shielded.resistance(CloakingField.GRAVITIC, 1, ShieldState.calibrate(1, false)), 2.5);
        assertFalse(shielded.active(CloakingField.PHASE, 1));
        assertEquals(shielded.resistance(CloakingField.PHASE, 1, ShieldState.calibrate(2, false)), 0.0);
        assertEquals(shielded.resolveHit(9, CloakingField.PHASE, 1).hullDamage(), 9.0);
        assertEquals(shielded.resolveHit(9, CloakingField.SPECTRAL, 1).hullDamage(), 0.0);
        assertEquals(shielded.resolveHit(9, true, CloakingField.SPECTRAL, 1).hullDamage(), 9.0);
        assertEquals(TorpedoRules.SHOOTDOWN_PENALTY, -6);
        assertEquals(TorpedoRules.ARMOR, 2);
        assertEquals(TorpedoRules.VITALITY, 3);
    }

    @Test
    public void forcedEnginesJumpKeysAndRadioDelay() {
        assertEquals(NavigationRules.forcedEngineSpeed(10, true), 12);
        assertEquals(NavigationRules.forcedEngineSpeed(10, false), 10);
        assertEquals(NavigationRules.JUMP_KEY_MIN_PRICE, 250);
        assertEquals(NavigationRules.JUMP_KEY_MAX_PRICE, 500);
        assertEquals(NavigationRules.radioMessageDays(4, 2), 3.0);
        expectThrows(IllegalArgumentException.class, () -> NavigationRules.radioMessageDays(-1, 2));
    }
}
