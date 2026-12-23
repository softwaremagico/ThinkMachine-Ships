package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class SystemsTest {
    @Test
    public void minimumCrewAndPayIncludeAutomationAndGunners() {
        Ship frigate = new Ship(ShipSize.TRANSPORT, 5, true, false);
        ShipDesign design = new ShipDesign(frigate, java.util.List.of(EquipmentCatalog.automation(5, 4),
                Weapon.LIGHT_MESON.equipment(false, false)));
        assertEquals(design.crewRequirements(), new CrewRules.Requirements(1, 1, 9, 4, 0));
        assertEquals(design.minimumCrew(), 19);
        assertEquals(design.minimumCrewMonthlyPay(CrewRules.Quality.VETERAN, true), 446.0);
    }

    @Test
    public void shieldHitUsesGeneratorDamageAndActiveFieldBeforeDepletingVitality() {
        ShieldState shield = ShieldState.charged(EquipmentCatalog.Shield.STANDARD);
        ShieldState.Calibration calibration = ShieldState.calibrate(1, false);
        ShieldState.HitResult hit = shield.resolveIncomingHit(5, false, 8, CombatRules.Damage.MEDIUM,
                calibration, CloakingField.GRAVITIC);
        assertTrue(hit.blocked());
        assertEquals(hit.shield().vitality(), 4.5);
        assertEquals(hit.hullDamage(), 0.0);
        assertEquals(hit.shield().recharge(10, CombatRules.Damage.MEDIUM).vitality(), 7.5);
        ShieldState.HitResult finalHit = hit.shield().resolveIncomingHit(20, false, 8, CombatRules.Damage.MEDIUM,
                calibration, CloakingField.GRAVITIC);
        assertTrue(finalHit.blocked());
        assertEquals(finalHit.shield().vitality(), 0.0);
        assertEquals(finalHit.hullDamage(), 0.0);
        assertEquals(shield.resolveIncomingHit(5, true, 8, CombatRules.Damage.INTACT, calibration, null)
                .hullDamage(), 5.0);
        assertEquals(shield.resolveIncomingHit(5, false, 8, CombatRules.Damage.SERIOUS, calibration, null)
                .hullDamage(), 5.0);
        assertEquals(shield.resolveIncomingHit(5, false, 8, CombatRules.Damage.INTACT, calibration, CloakingField.PHASE)
                .hullDamage(), 5.0);
    }

    @Test
    public void auxiliaryEquipmentMustMatchTheHullAndTemporaryBonusLimits() {
        Ship fighter = new Ship(ShipSize.SHUTTLE, 8, true, false);
        Ship frigate = new Ship(ShipSize.TRANSPORT, 8, true, false);
        Equipment jets = EquipmentCatalog.propulsionJets(fighter, 2);
        Equipment afterburner = EquipmentCatalog.afterburner(fighter, 5, true, 1).miniaturized();
        Equipment supplies = SupplyUpgrade.DEEP_SPACE.equipment(frigate).miniaturized();
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(fighter, java.util.List.of(jets, jets)));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(frigate, java.util.List.of(jets)));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(frigate, java.util.List.of(afterburner)));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(fighter, java.util.List.of(supplies)));
        ShipDesign fitted = new ShipDesign(fighter, java.util.List.of(jets, afterburner));
        assertEquals(fitted.maneuverability(true, true), 4);
        ShipDesign longRange = new ShipDesign(frigate, java.util.List.of(supplies));
        assertEquals(longRange.supplyUpgrade().orElseThrow(), SupplyUpgrade.DEEP_SPACE);
        assertEquals(longRange.supplyWeeks(), 52);
    }

    @Test
    public void aerodynamicHullCanBeBuiltButCannotBeRetrofitted() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 4, false, false);
        Shipyard yard = new Shipyard(false, 2, java.util.Map.of(
                Shipyard.Category.CONSTRUCTION, 4, Shipyard.Category.SENSORS, 4,
                Shipyard.Category.PROPULSION, 4, Shipyard.Category.LIFE_SUPPORT, 4));
        Equipment aerodynamic = EquipmentCatalog.aerodynamicHull(ship);
        ShipDesign design = new ShipDesign(ship, java.util.List.of(aerodynamic));
        assertTrue(yard.canBuild(ship));
        assertTrue(design.canInstallAt(yard));
        assertFalse(yard.canRetrofit(aerodynamic));
        assertTrue(yard.canRetrofit(EquipmentCatalog.landingGear(ship)));
        assertFalse(yard.canRetrofit(EquipmentCatalog.jumpDrive(ship, 2)));
    }

    @Test
    public void constructionBayRequiresSizeTechnologyCrewAndSupplies() {
        Bay.Size bay = Bay.Size.FREIGHTER;
        assertTrue(Bay.canStartConstruction(bay, Bay.Size.FREIGHTER, 6, 6, 25, true));
        assertFalse(Bay.canStartConstruction(bay, Bay.Size.TRANSPORT, 6, 6, 25, true));
        assertFalse(Bay.canStartConstruction(bay, Bay.Size.FREIGHTER, 7, 6, 25, true));
        assertFalse(Bay.canStartConstruction(bay, Bay.Size.FREIGHTER, 6, 6, 24, true));
        assertFalse(Bay.canStartConstruction(bay, Bay.Size.FREIGHTER, 6, 6, 25, false));
    }

    @Test
    public void publishedSupplyDurationsAndMiniaturizedPropulsion() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 8, false, false);
        int[] weeks = {4, 8, 16, 24, 52};
        for (int grade = 1; grade <= 5; grade++) {
            Equipment supplies = EquipmentCatalog.extendedSupplies(ship, grade);
            assertEquals(new ShipDesign(ship, java.util.List.of(supplies)).supplyWeeks(), weeks[grade - 1]);
            assertEquals(new ShipDesign(ship, java.util.List.of(supplies.miniaturized())).supplyWeeks(), weeks[grade - 1]);
        }
        ShipDesign design = new ShipDesign(ship, java.util.List.of(
                EquipmentCatalog.improvedEngines(ship, 2).miniaturized(),
                EquipmentCatalog.jumpDrive(ship, 2).miniaturized()));
        assertEquals(design.speedPercent(), 14);
        assertEquals(design.jumpCount(), 2);
    }

    @Test
    public void stationsCannotMoveEvenWithInstalledEngines() {
        Ship station = new Ship(ShipSize.FREIGHTER, 5, false, true);
        ShipDesign design = new ShipDesign(station, java.util.List.of(EquipmentCatalog.improvedEngines(station, 1)));
        assertEquals(design.speedPercent(), 0);
        expectThrows(IllegalStateException.class, () -> design.maneuverability(false, false));
    }

    @Test
    public void designIncludesEachCapacityExpansion() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 5, false, false);
        ShipDesign design = new ShipDesign(ship, java.util.List.of(
                ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 2).equipment(),
                ExpansionRules.create(ship, ExpansionRules.Type.EXTERNAL_CARGO, 4, 2).equipment(),
                ExpansionRules.create(ship, ExpansionRules.Type.PASSENGERS, 4, 2).equipment(),
                ExpansionRules.create(ship, ExpansionRules.Type.REINFORCED_HULL, 5, 2).equipment()));
        assertEquals(design.internalCargo(), 70.0);
        assertEquals(design.externalCargo(), 40.0);
        assertEquals(design.passengers(), 30.0);
        assertEquals(design.vitality(), 17.0);
        assertEquals(OperatingRules.overloadedPassengers(design), 2800.0);
        ShipDesign original = new ShipDesign(ship, java.util.List.of());
        assertEquals(original.internalCargo(), 50.0);
        assertEquals(original.externalCargo(), 0.0);
        assertEquals(original.passengers(), 20.0);
        assertEquals(original.vitality(), 15.0);
    }

    @Test
    public void repeatedPropulsionUpgradesCannotBypassLimits() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment engines = EquipmentCatalog.improvedEngines(ship, 1);
        new ShipDesign(ship, java.util.List.of(engines, engines));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, java.util.List.of(engines, engines, engines)));
        Equipment jump = EquipmentCatalog.jumpDrive(ship, 1).miniaturized();
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, java.util.List.of(jump, jump)));
        Equipment jets = EquipmentCatalog.maneuverJets(ship, 1);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, java.util.List.of(jets, jets)));
        Ship other = new Ship(ShipSize.SHUTTLE, 8, false, false);
        expectThrows(IllegalArgumentException.class,
                () -> new ShipDesign(ship, java.util.List.of(EquipmentCatalog.improvedEngines(other, 1))));
    }

    @Test
    public void maneuverJetsUsePublishedTableUpToFive() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 8, true, false);
        ShipDesign jets5 = new ShipDesign(ship, java.util.List.of(EquipmentCatalog.maneuverJets(ship, 5)));
        assertEquals(jets5.maneuverability(false, false), 1); // base -4 +5
        // NT6 allows total +3; NT8 allows total +5.
        Equipment jets3 = EquipmentCatalog.maneuverJets(ship, 3);
        new ShipDesign(ship, java.util.List.of(jets3));
        expectThrows(IllegalArgumentException.class,
                () -> new ShipDesign(ship, java.util.List.of(EquipmentCatalog.maneuverJets(ship, 3),
                        EquipmentCatalog.maneuverJets(ship, 2))));
        expectThrows(IllegalArgumentException.class,
                () -> new ShipDesign(ship, java.util.List.of(EquipmentCatalog.maneuverJets(ship, 3),
                        EquipmentCatalog.maneuverJets(ship, 3))));
    }

    @Test
    public void bays() {
        Ship carrier = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertEquals(Bay.equipment(carrier, Bay.Type.LANDING, Bay.Size.SHUTTLE).installedHp(), 6.0);
        expectThrows(IllegalArgumentException.class,
                () -> Bay.equipment(carrier, Bay.Type.LANDING, Bay.Size.FREIGHTER));
        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.VEHICLE, true), 4);
        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.SHUTTLE, false), 0);
    }

    @Test
    public void expansionLimits() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, false, false);
        assertEquals(ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 8).equipment().installedPrice(), 4000.0);
        expectThrows(IllegalArgumentException.class,
                () -> ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 9));
        assertEquals(ExpansionRules.combine(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 4, 4).hp(), 8);
        expectThrows(IllegalArgumentException.class,
                () -> ExpansionRules.combine(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 5, 5));
        assertEquals(ExpansionRules.create(ship, ExpansionRules.Type.REINFORCED_HULL, 5, 5).hp(), 5);
    }

    @Test
    public void shieldsAndCloaking() {
        ShieldState state = ShieldState.charged(EquipmentCatalog.Shield.DWARF).hit(20);
        assertFalse(state.active());
        assertEquals(state.recharge(2).vitality(), 1.0);
        ShieldState charged = ShieldState.charged(EquipmentCatalog.Shield.DWARF);
        ShieldState.HitResult finalHit = charged.resolveHit(20, false);
        assertTrue(finalHit.blocked());
        assertEquals(finalHit.hullDamage(), 0.0);
        assertFalse(finalHit.shield().active());
        assertEquals(charged.resolveHit(4, true).hullDamage(), 4.0);
        assertEquals(finalHit.shield().resolveHit(2, false).hullDamage(), 2.0);
        Ship ship = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertEquals(CloakingField.SPECTRAL.equipment(ship, 2).installedHp(), 8.0);
        assertEquals(CloakingField.SPECTRAL.lightSensorModifier(2), -6);
        assertTrue(CloakingField.PHASE.shieldsDisabled());
    }

    @Test
    public void operatingCostsAndRam() {
        assertEquals(StandardCosts.food(10, 7), 14.0);
        assertEquals(StandardCosts.jumpMap(4), 400);
        assertEquals(StandardCosts.probe(500, 14, false), 590);
        assertEquals(StandardCosts.probe(500, 14, true), 860);
        expectThrows(IllegalArgumentException.class, () -> StandardCosts.probe(0, 11, false));
        Ship attacker = new Ship(ShipSize.FREIGHTER, 5, false, false);
        Ship target = new Ship(ShipSize.TRANSPORT, 5, false, false);
        CombatRules.RamDamage result = CombatRules.ram(attacker, target, 2, 1, 1, false, false, 0);
        assertEquals(result.attacker(), 7.0);
        assertEquals(result.target(), 9.0);
    }

    @Test
    public void automationAndFactionTechnology() {
        assertEquals(AutomationCatalog.autoGunner(9, 3).technologyLevel(), 5);
        assertEquals(AutomationCatalog.autoGunner(9, 3).installedPrice(), 2700.0);
        assertEquals(AutomationCatalog.combatPilot(new Ship(ShipSize.TRANSPORT, 4, false, false), 8).installedPrice(), 9600.0);
        assertEquals(ShipyardTechnology.HAWKWOOD.shipyard(true, 4).level(Shipyard.Category.SHIELDS), 7);
        expectThrows(IllegalArgumentException.class, () -> AutomationCatalog.dataAnalyst(14));
    }

    @Test
    public void missilesAndMines() {
        assertEquals(Missile.SWARM.hits(), 4);
        assertEquals(Missile.SPARROW.price(true), 500);
        assertEquals(Missile.SPARROW.difficultyModifier(true, true), 5);
        expectThrows(IllegalArgumentException.class, () -> Missile.PLASMA_BOMB.price(true));
        Minefield field = new Minefield(5, 4);
        assertEquals(field.ammunitionUsed(), 20L);
        assertEquals(field.damageDicePerHit(), 8L);
        assertTrue(field.hits(5));
        assertFalse(field.hits(6));
    }

    @Test
    public void additionalEquipment() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        assertEquals(EscapePod.SINGLE.equipment().installedHp(), 0.5);
        assertEquals(EscapePod.SINGLE.suppliesDuration(), "1 week");
        assertEquals(EscapePod.LIFEBOAT.suppliesDuration(), "1 month");
        assertEquals(SupplyUpgrade.EXPEDITION.duration(), "4 months");
        assertEquals(SupplyUpgrade.EXPEDITION.equipment(shuttle).technologyLevel(), 6);
        assertEquals(EquipmentCatalog.ecm(5).technologyLevel(), 6);
        assertEquals(EquipmentCatalog.ecm(8).technologyLevel(), 8);
        expectThrows(IllegalArgumentException.class, () -> EquipmentCatalog.ecm(9));
        assertEquals(EquipmentCatalog.propulsionJets(shuttle, 2).installedHp(), 0.5);
        assertEquals(EquipmentCatalog.quantumDetonator(shuttle, true).technologyLevel(), 6);
        assertEquals(EquipmentCatalog.mineLayer(1, true).installedHp(), 110.0);
        assertEquals(EquipmentCatalog.mineLayer(1, true).installedPrice(), 24000.0);
        assertEquals(EquipmentCatalog.afterburner(shuttle, 5, true, 1).installedPrice(), 1000.0);
        assertEquals(AutomationCatalog.autopilot(4, true, true).installedPrice(), 1500.0);
        assertEquals(AutomationCatalog.mapper(4, true).installedPrice(), 2200.0);
        expectThrows(IllegalArgumentException.class, () -> EquipmentCatalog.afterburner(
                new Ship(ShipSize.TRANSPORT, 4, false, false), 5, false, 1));
    }
}
