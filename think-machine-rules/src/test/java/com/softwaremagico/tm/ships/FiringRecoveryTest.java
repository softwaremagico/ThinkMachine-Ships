package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class FiringRecoveryTest {
    @Test
    public void publishedSurfaceAttacksIdentifyAmmunitionRequirementsAndContradictoryMesonText() {
        assertEquals(FiringRules.surfaceAttack(Weapon.LIGHT_MESON), FiringRules.SurfaceAttack.ALLOWED);
        assertEquals(FiringRules.surfaceAttack(Weapon.MEDIUM_MESON), FiringRules.SurfaceAttack.ALLOWED);
        assertEquals(FiringRules.surfaceAttack(Weapon.HEAVY_MESON), FiringRules.SurfaceAttack.CONTRADICTORY);
        assertEquals(FiringRules.surfaceAttack(Weapon.HEAVY_PLASMA), FiringRules.SurfaceAttack.ALLOWED);
        assertEquals(FiringRules.surfaceAttack(Weapon.MEDIUM_PLASMA), FiringRules.SurfaceAttack.DISALLOWED);
        assertEquals(FiringRules.surfaceAttack(Weapon.HEAVY_PROJECTILE),
                FiringRules.SurfaceAttack.HEAT_RESISTANT_AMMUNITION_REQUIRED);
    }

    @Test
    public void repeatingBlasterRechargeHasOneAttemptPerTurnAndLongBurstDelay() {
        FiringRules.BlasterRecharge burst = FiringRules.blasterRechargeAfterBurst(FiringRules.RepeatingBlasterMode.BURST, 2);
        assertTrue(burst.canAttempt(2));
        FiringRules.BlasterRecharge failed = burst.attempt(2, 15);
        assertFalse(failed.canFire(2));
        expectThrows(IllegalStateException.class, () -> failed.attempt(2, 14));
        assertTrue(failed.attempt(3, 14).canFire(3));
        FiringRules.BlasterRecharge longBurst = FiringRules.blasterRechargeAfterBurst(
                FiringRules.RepeatingBlasterMode.LONG_BURST, 2);
        assertFalse(longBurst.canAttempt(2));
        FiringRules.BlasterRecharge recharged = longBurst.attempt(3, 14);
        assertFalse(recharged.canFire(3));
        assertTrue(recharged.canFire(4));
    }

    @Test
    public void torpedoPointBlankRequiresAnApproachTurn() {
        assertTrue(TorpedoRules.canLaunch(false, false, 0));
        assertFalse(TorpedoRules.canLaunch(true, false, 0));
        assertTrue(TorpedoRules.canLaunch(true, false, 1));
        assertFalse(TorpedoRules.canLaunch(true, true, 1));
        assertFalse(TorpedoRules.canLaunch(false, true, 0));
    }

    @Test
    public void firingModes() {
        assertEquals(FiringRules.rockets(FiringRules.Mode.SALVO, 6), new FiringRules.Attack(6, 0, 3));
        assertEquals(FiringRules.missiles(FiringRules.Mode.BURST, 3), new FiringRules.Attack(3, 1, 1));
        assertEquals(FiringRules.rockets(FiringRules.Mode.FULL, 2).ammunition(), 2);
        expectThrows(IllegalArgumentException.class, () -> FiringRules.missiles(FiringRules.Mode.FULL, 12));
        expectThrows(IllegalArgumentException.class, () -> FiringRules.rockets(FiringRules.Mode.SALVO, 5));
        assertEquals(FiringRules.range(Weapon.LIGHT_MESON, 5), new FiringRules.Range(true, -4));
        assertFalse(FiringRules.range(Weapon.LIGHT_LASER, 2).allowed());
        assertFalse(FiringRules.range(Weapon.LIGHT_MESON, 5.1).allowed());
        assertEquals(FiringRules.aimedShotModifier(CombatRules.Location.HULL), -2);
        assertEquals(FiringRules.aimedShotModifier(CombatRules.Location.SENSORS), -6);
        assertEquals(FiringRules.antiArmorProtection(5), 3);
        assertEquals(FiringRules.antiArmorBlasterShieldBonus(), 2);
        assertEquals(FiringRules.defensiveBeamModifier(false, true), -3);
        assertEquals(FiringRules.laserDamageModifier(FiringRules.LaserEnvironment.NEBULA), -3);
        assertEquals(FiringRules.repeatingBlaster(FiringRules.RepeatingBlasterMode.LONG_BURST),
                new FiringRules.BlasterAttack(-2, 3, false));
        assertTrue(FiringRules.rechargeCapacitor(14));
        assertFalse(FiringRules.rechargeCapacitor(15));
        assertEquals(FiringRules.electromagneticTorpedoSystemHits(true, true), 8);
        assertEquals(FiringRules.electromagneticTorpedoSystemHits(false, true), 0);
        assertEquals(FiringRules.ballisticBurstAmmunition(), 100);
    }

    @Test
    public void empTorpedoSkipsHullAndCrewButCanHitASystemRepeatedly() {
        assertEquals(FiringRules.electromagneticTorpedoLocations(true, false, false, 1, 12, 12, 19, 20),
                java.util.List.of(CombatRules.Location.SENSORS, CombatRules.Location.SENSORS));
        assertEquals(FiringRules.electromagneticTorpedoLocations(true, true, true, 11, 12, 13, 14, 15, 16, 17, 19),
                java.util.List.of(CombatRules.Location.ENGINES, CombatRules.Location.SENSORS,
                        CombatRules.Location.LIFE_SUPPORT, CombatRules.Location.WEAPONS, CombatRules.Location.CARGO,
                        CombatRules.Location.MANEUVER_THRUSTERS, CombatRules.Location.JUMP_DRIVE,
                        CombatRules.Location.COMPUTERS));
        assertTrue(FiringRules.electromagneticTorpedoLocations(false, false, true).isEmpty());
        expectThrows(IllegalArgumentException.class,
                () -> FiringRules.electromagneticTorpedoLocations(true, false, true, 11));
        assertEquals(FiringRules.electromagneticTorpedoPrice(false), 2000);
        assertEquals(FiringRules.electromagneticTorpedoPrice(true), 3000);
        SystemDamageState sensors = new SystemDamageState(4, 3).damageOneGrade().damageOneGrade();
        assertEquals(sensors.grade(), CombatRules.Damage.MEDIUM);
        SystemDamageState destroyed = sensors.damageOneGrade().damageOneGrade();
        assertEquals(destroyed.grade(), CombatRules.Damage.DESTROYED);
        assertEquals(destroyed.damageOneGrade(), destroyed);
    }

    @Test
    public void salvageAndRepairs() {
        assertEquals(RecoveryRules.salvage(1), RecoveryRules.Salvage.INTACT);
        assertEquals(RecoveryRules.salvage(4), RecoveryRules.Salvage.SERIOUS_DAMAGE);
        assertEquals(RecoveryRules.salvage(5), RecoveryRules.Salvage.PARTS);
        assertEquals(RecoveryRules.salvage(6), RecoveryRules.Salvage.VAPORIZED);
        assertTrue(RecoveryRules.nanoengineerRepair(5, true));
        assertFalse(RecoveryRules.nanoengineerRepair(5, false));
        assertEquals(RecoveryRules.Patch.HIGH_TECH.tons(3), 1.5);
    }

    @Test
    public void salvageAppliesDamageToTheExistingGrade() {
        CombatRules.Damage intact = CombatRules.Damage.INTACT;
        CombatRules.Damage light = CombatRules.Damage.LIGHT;
        CombatRules.Damage serious = CombatRules.Damage.SERIOUS;
        CombatRules.Damage destroyed = CombatRules.Damage.DESTROYED;
        assertEquals(RecoveryRules.recover(light, 1), new RecoveryRules.RecoveredSystem(light, intact, 0));
        assertEquals(RecoveryRules.recover(light, 2).damage(), CombatRules.Damage.MEDIUM);
        assertEquals(RecoveryRules.recover(light, 3), new RecoveryRules.RecoveredSystem(serious, light, 0));
        assertEquals(RecoveryRules.recover(intact, 4), new RecoveryRules.RecoveredSystem(serious, light, 0));
        assertEquals(RecoveryRules.recover(light, 4).damage(), destroyed);
        assertEquals(RecoveryRules.recover(intact, 5), new RecoveryRules.RecoveredSystem(destroyed, destroyed, 1));
        assertEquals(RecoveryRules.recover(intact, 6), new RecoveryRules.RecoveredSystem(destroyed, destroyed, 0));
    }

    @Test
    public void recoveredComponentsRespectTheirPermanentDamageFloor() {
        RecoveryRules.RecoveredSystem recovered = RecoveryRules.recover(CombatRules.Damage.INTACT, 3);
        RepairProgress medium = RepairProgress.start(ShipSize.SHUTTLE, CombatRules.Damage.MEDIUM).work(10, false);
        expectThrows(IllegalStateException.class, () -> recovered.finishRepair(medium, 0));
        RecoveryRules.RecoveredSystem repaired = recovered.finishRepair(medium, 1);
        assertEquals(repaired.damage(), CombatRules.Damage.LIGHT);
        RepairProgress light = RepairProgress.start(ShipSize.SHUTTLE, CombatRules.Damage.LIGHT).work(5, false);
        expectThrows(IllegalStateException.class, () -> repaired.finishRepair(light, 1));
    }

    @Test
    public void dismantlingAndNanoengineersUsePatchesAtThePublishedRates() {
        SystemDamageState damaged = new SystemDamageState(4, 5);
        RecoveryRules.Cannibalization result = RecoveryRules.cannibalize(SystemEffects.System.ENGINES, damaged, 2);
        assertEquals(result.patches(), 2);
        assertEquals(result.hours(), 2);
        assertEquals(result.category(), RecoveryRules.Patch.HIGH_TECH);
        assertEquals(result.remainingSystem().grade(), CombatRules.Damage.SERIOUS);
        expectThrows(IllegalArgumentException.class, () -> RecoveryRules.cannibalize(
                SystemEffects.System.ENGINES, result.remainingSystem(), 2));
        assertEquals(RecoveryRules.nanoengineerRepair(damaged, 5, 1),
                new RecoveryRules.NanoRepair(new SystemDamageState(4, 1), 1));
        assertEquals(RecoveryRules.nanoengineerRepair(damaged, 6, 1), new RecoveryRules.NanoRepair(damaged, 0));
        assertEquals(RecoveryRules.nanoengineerRepair(damaged, 5, 0), new RecoveryRules.NanoRepair(damaged, 0));
        assertEquals(RecoveryRules.nanoengineerHullRepair(3, 10, 4, 5, 6), new RecoveryRules.NanoHullRepair(1, 2));
        assertEquals(RecoveryRules.nanoengineerHullRepair(3, 1, 4, 5, 6), new RecoveryRules.NanoHullRepair(2, 1));
        expectThrows(IllegalArgumentException.class, () -> RecoveryRules.nanoengineerHullRepair(3, 1, 5, 6));
    }

    @Test
    public void stealthTreatment() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 6, false, false);
        Equipment treatment = StealthHull.SIGNATURE_REDUCTION.equipment(ship, 2, 10);
        assertEquals(treatment.installedHp(), 4.0);
        assertEquals(treatment.installedPrice(), 24000.0);
        assertEquals(StealthHull.REFRACTOR.visualModifier(2), -4);
        expectThrows(IllegalArgumentException.class, () -> StealthHull.SIGNATURE_REDUCTION.visualModifier(4));
    }
}
