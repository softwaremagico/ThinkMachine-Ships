package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

/** Direct tests for catalogue and record APIs not covered by the table-driven tests. */
public class CatalogCoverageTest {
    @Test
    public void costedEquipmentDetails() {
        Ship transport = new Ship(ShipSize.TRANSPORT, 6, false, false);
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);

        Equipment jets = EquipmentCatalog.maneuverJets(transport, 3);
        assertEquals(jets.technologyLevel(), 6);
        assertEquals(jets.installedHp(), 12.0);
        assertEquals(jets.installedPrice(), 6000.0);
        Equipment jetsMax = EquipmentCatalog.maneuverJets(transport, 5);
        assertEquals(jetsMax.technologyLevel(), 8);
        assertEquals(jetsMax.installedHp(), 20.0);
        assertEquals(jetsMax.installedPrice(), 10000.0);

        assertEquals(EquipmentCatalog.navicom(2).technologyLevel(), 5);
        assertEquals(EquipmentCatalog.navicom(4).installedPrice(), 8000.0);

        Equipment tractor = EquipmentCatalog.tractorBeam(20);
        assertEquals(tractor.technologyLevel(), 8);
        assertEquals(tractor.installedHp(), 20.0);
        assertEquals(tractor.installedPrice(), 30000.0);

        Equipment aquatic = EquipmentCatalog.aquaticHull(transport);
        assertEquals(aquatic.technologyLevel(), 4);
        assertEquals(aquatic.installedHp(), 8.0);
        assertEquals(aquatic.installedPrice(), 2800.0);
        expectThrows(IllegalArgumentException.class,
                () -> EquipmentCatalog.aquaticHull(new Ship(ShipSize.TITAN, 4, false, false)));

        Equipment prow = EquipmentCatalog.reinforcedProw(transport);
        assertEquals(prow.installedHp(), 12.0);
        assertEquals(prow.installedPrice(), 6000.0);

        assertEquals(EquipmentCatalog.probeLauncher().installedPrice(), 200.0);
        assertEquals(EquipmentCatalog.hullElectrification(transport).installedHp(), 4.0);
        assertEquals(EquipmentCatalog.hullElectrification(transport).installedPrice(), 500.0);
        assertEquals(EquipmentCatalog.nanoengineers().technologyLevel(), 8);
        assertEquals(EquipmentCatalog.nanoengineers().installedPrice(), 1000000.0);
        assertEquals(EquipmentCatalog.quantumDetonator(shuttle, false).technologyLevel(), 5);
        assertEquals(EquipmentCatalog.propulsionJets(transport, 2).installedHp(), 2.0);
        assertEquals(EquipmentCatalog.propulsionJets(transport, 2).installedPrice(), 200.0);
        assertEquals(EquipmentCatalog.ecm(6).installedPrice(), 15000.0);
        assertEquals(EquipmentCatalog.ecm(8).installedPrice(), 20000.0);
        assertEquals(EquipmentCatalog.ecm(8).technologyLevel(), 8);
        assertEquals(EquipmentCatalog.mineLayer(0, false).installedHp(), 80.0);
        assertEquals(EquipmentCatalog.mineLayer(0, false).installedPrice(), 10000.0);
    }

    @Test
    public void standardCostsAndBays() {
        assertEquals(StandardCosts.buoy(0), 300);
        assertEquals(StandardCosts.buoy(500), 800);
        expectThrows(IllegalArgumentException.class, () -> StandardCosts.buoy(-1));
        expectThrows(ArithmeticException.class, () -> StandardCosts.buoy(Integer.MAX_VALUE));

        assertEquals(Bay.constructionWorkers(Bay.Size.VEHICLE), 2);
        assertEquals(Bay.constructionWorkers(Bay.Size.SHUTTLE), 10);
        assertEquals(Bay.constructionWorkers(Bay.Size.FREIGHTER), 25);
        assertEquals(Bay.constructionWorkers(Bay.Size.TRANSPORT), 50);
        assertEquals(Bay.constructionWorkers(Bay.Size.HEAVY_FREIGHTER), 100);

        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.VEHICLE, true), 4);
        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.SHUTTLE, true), 2);
        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.FREIGHTER, false), 1);
        assertEquals(Bay.landingCapacity(Bay.Size.FREIGHTER, Bay.Size.TRANSPORT, true), 0);

        Ship station = new Ship(ShipSize.SHUTTLE, 4, true, true);
        assertEquals(Bay.equipment(station, Bay.Type.LANDING, Bay.Size.SHUTTLE).installedHp(), 6.0);
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        expectThrows(IllegalArgumentException.class,
                () -> Bay.equipment(shuttle, Bay.Type.LANDING, Bay.Size.SHUTTLE));
        expectThrows(IllegalArgumentException.class,
                () -> Bay.equipment(station, Bay.Type.CONSTRUCTION, Bay.Size.TRANSPORT));
    }

    @Test
    public void equipmentValidation() {
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("", Shipyard.Category.SENSORS, 4, 1, 1, false, true, false));
        expectThrows(NullPointerException.class,
                () -> new Equipment("Sensor", null, 4, 1, 1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 3, 1, 1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 9, 1, 1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 4, -1, 1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 4, Double.NaN, 1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 4, 1, -1, false, true, false));
        expectThrows(IllegalArgumentException.class,
                () -> new Equipment("Sensor", Shipyard.Category.SENSORS, 4, 1, 1, false, false, true));
    }

    @Test
    public void weaponTableAccessors() {
        assertEquals(Weapon.LIGHT_BALLISTIC.damageDice(), 2);
        assertEquals(Weapon.LIGHT_BALLISTIC.difficultyModifier(), 0);
        assertEquals(Weapon.LIGHT_BALLISTIC.ammunition(), 500);
        assertEquals(Weapon.LIGHT_MESON.damageDice(), 12);
        assertEquals(Weapon.LIGHT_MESON.difficultyModifier(), -1);
        assertEquals(Weapon.LIGHT_MESON.ammunition(), 0);
        assertEquals(Weapon.HEAVY_PROJECTILE.damageDice(), 10);
        assertEquals(Weapon.HEAVY_PROJECTILE.difficultyModifier(), -3);
        assertEquals(Weapon.HEAVY_PROJECTILE.ammunition(), 4);
        assertEquals(Weapon.SINGLE_MISSILE_SYSTEM.damageDice(), 0);
        assertEquals(Weapon.SINGLE_MISSILE_SYSTEM.ammunition(), 1);

        assertEquals(Weapon.SINGLE_MISSILE_SYSTEM.equipment(true, false).installedHp(), 1.0);
        assertEquals(Weapon.LIGHT_BALLISTIC.equipment(true, true).installedHp(), 2.5);
        assertEquals(Weapon.LIGHT_BALLISTIC.equipment(true, true).installedPrice(), 2000.0);
        expectThrows(IllegalArgumentException.class, () -> Weapon.LIGHT_MESON.equipment(true, false));
    }

    @Test
    public void escapePodsAndMissiles() {
        assertEquals(EscapePod.SINGLE.passengers(), 1);
        assertEquals(EscapePod.SINGLE.armor(), 1);
        assertEquals(EscapePod.SINGLE.vitality(), 2);
        assertEquals(EscapePod.SINGLE.speedPercent(), 4);
        assertEquals(EscapePod.SINGLE.equipment().technologyLevel(), 4);
        assertEquals(EscapePod.SINGLE.equipment().installedHp(), 0.5);
        assertEquals(EscapePod.SINGLE.equipment().installedPrice(), 500.0);
        assertEquals(EscapePod.MEDIUM.passengers(), 4);
        assertEquals(EscapePod.MEDIUM.armor(), 2);
        assertEquals(EscapePod.MEDIUM.vitality(), 4);
        assertEquals(EscapePod.LIFEBOAT.passengers(), 8);
        assertEquals(EscapePod.LIFEBOAT.vitality(), 6);
        assertEquals(EscapePod.LIFEBOAT.equipment().technologyLevel(), 6);
        assertEquals(EscapePod.LIFEBOAT.equipment().installedHp(), 4.0);

        assertEquals(Missile.SPARROW.technologyLevel(), 5);
        assertEquals(Missile.SPARROW.damageDice(), 7);
        assertEquals(Missile.SPARROW.price(false), 250);
        assertEquals(Missile.SPARROW.price(true), 500);
        assertEquals(Missile.SPARROW.difficultyModifier(false, false), 4);
        assertEquals(Missile.SPARROW.difficultyModifier(false, true), 4);
        assertEquals(Missile.SPARROW.difficultyModifier(true, false), 4);
        assertEquals(Missile.SPARROW.difficultyModifier(true, true), 5);
        assertEquals(Missile.COMET.damageDice(), 9);
        assertEquals(Missile.EAGLE.damageDice(), 11);
        assertEquals(Missile.SWARM.damageDice(), 5);
        assertEquals(Missile.SWARM.hits(), 4);
        assertTrue(Missile.ATMOSPHERIC_BOMB.bomb());
        assertEquals(Missile.ATMOSPHERIC_BOMB.technologyLevel(), 4);
        assertEquals(Missile.ATMOSPHERIC_BOMB.difficultyModifier(false, false), -4);
        assertEquals(Missile.PLASMA_BOMB.technologyLevel(), 6);
        assertEquals(Missile.PLASMA_BOMB.damageDice(), 20);
        assertEquals(Missile.PLASMA_BOMB.price(false), 300);
        expectThrows(IllegalArgumentException.class, () -> Missile.PLASMA_BOMB.price(true));
        expectThrows(IllegalArgumentException.class, () -> Missile.PLASMA_BOMB.difficultyModifier(true, true));
    }

    @Test
    public void minesAndSignatureTreatments() {
        Minefield field = new Minefield(20, 1);
        assertEquals(field.detectionModifier(), 1);
        assertEquals(field.ammunitionUsed(), 20L);
        assertEquals(field.damageDicePerHit(), 2L);
        assertTrue(field.hits(20));
        expectThrows(IllegalArgumentException.class, () -> field.hits(21));
        expectThrows(IllegalArgumentException.class, () -> new Minefield(0, 1));
        expectThrows(IllegalArgumentException.class, () -> new Minefield(21, 1));
        expectThrows(IllegalArgumentException.class, () -> new Minefield(1, 0));
        assertEquals(new Minefield(20, Integer.MAX_VALUE).ammunitionUsed(), 42949672940L);
        assertEquals(new Minefield(20, Integer.MAX_VALUE).damageDicePerHit(), 4294967294L);

        Ship transport = new Ship(ShipSize.TRANSPORT, 6, false, false);
        assertEquals(CloakingField.SPECTRAL.visualModifier(1), -2);
        assertEquals(CloakingField.SPECTRAL.lightSensorModifier(1), -3);
        assertEquals(CloakingField.SPECTRAL.otherSensorModifier(1), 0);
        assertEquals(CloakingField.SPECTRAL.shieldResistanceMultiplier(), 0.5);
        assertEquals(CloakingField.GRAVITIC.visualModifier(1), -1);
        assertEquals(CloakingField.GRAVITIC.lightSensorModifier(1), -1);
        assertEquals(CloakingField.GRAVITIC.otherSensorModifier(1), -3);
        assertTrue(CloakingField.PHASE.shieldsDisabled());
        assertEquals(CloakingField.PHASE.shieldResistanceMultiplier(), 0.0);
        assertEquals(CloakingField.PHASE.visualModifier(2), -4);
        assertEquals(CloakingField.TEMPORAL.otherSensorModifier(2), -2);
        assertTrue(CloakingField.TEMPORAL.shieldsDisabled());
        expectThrows(IllegalArgumentException.class, () -> CloakingField.SPECTRAL.visualModifier(4));

        assertEquals(StealthHull.SIGNATURE_REDUCTION.lightSensorModifier(1), -1);
        assertEquals(StealthHull.SIGNATURE_REDUCTION.otherSensorModifier(1), -1);
        assertEquals(StealthHull.SIGNATURE_REDUCTION.visualModifier(1), 0);
        assertEquals(StealthHull.LOW_SIGNATURE_COATING.lightSensorModifier(2), -2);
        assertEquals(StealthHull.LOW_SIGNATURE_COATING.otherSensorModifier(2), 0);
        assertEquals(StealthHull.REFRACTOR.lightSensorModifier(1), -2);
        assertEquals(StealthHull.REFRACTOR.otherSensorModifier(1), 0);
        assertEquals(StealthHull.REFRACTOR.visualModifier(1), -2);
        Equipment signature = StealthHull.SIGNATURE_REDUCTION.equipment(transport, 1, 10);
        assertEquals(signature.technologyLevel(), 5);
        assertEquals(signature.installedHp(), 2.0);
        assertEquals(signature.installedPrice(), 12000.0);
        assertEquals(StealthHull.LOW_SIGNATURE_COATING.equipment(transport, 1, 0).installedPrice(), 4000.0);
        assertEquals(StealthHull.REFRACTOR.equipment(transport, 1, 0).installedPrice(), 40000.0);
        expectThrows(IllegalArgumentException.class,
                () -> StealthHull.SIGNATURE_REDUCTION.equipment(transport, 1, 0));
        expectThrows(IllegalArgumentException.class,
                () -> StealthHull.SIGNATURE_REDUCTION.equipment(transport, 4, 10));
    }

    @Test
    public void stateValidation() {
        ShieldState charged = ShieldState.charged(EquipmentCatalog.Shield.DWARF);
        assertEquals(charged.vitality(), 5.0);
        assertEquals(charged.recharge(100).vitality(), 5.0);
        assertFalse(charged.hit(5).active());
        expectThrows(IllegalArgumentException.class,
                () -> charged.hit(5).hit(1));
        expectThrows(IllegalArgumentException.class,
                () -> new ShieldState(EquipmentCatalog.Shield.DWARF, 6.0));
        expectThrows(IllegalArgumentException.class,
                () -> new ShieldState(EquipmentCatalog.Shield.DWARF, -1.0));
        expectThrows(IllegalArgumentException.class,
                () -> new ShieldState(EquipmentCatalog.Shield.DWARF, Double.NaN));
        assertTrue(charged.resolveHit(5, true).hullDamage() > 0);

        SystemDamageState system = new SystemDamageState(4, 0);
        assertEquals(system.threshold(), 4.0);
        assertEquals(system.grade(), CombatRules.Damage.INTACT);
        SystemDamageState destroyed = system.hit(16);
        assertEquals(destroyed.grade(), CombatRules.Damage.DESTROYED);
        expectThrows(IllegalArgumentException.class, () -> destroyed.hit(1));
        expectThrows(IllegalArgumentException.class, () -> new SystemDamageState(0, 0));
        expectThrows(IllegalArgumentException.class, () -> new SystemDamageState(Double.NaN, 0));
        expectThrows(IllegalArgumentException.class, () -> new SystemDamageState(4, -1));
    }

    @Test
    public void allFactionTechnologyProfiles() {
        int[][] levels = {
                {5, 6, 7, 6, 6, 6, 6, 5},
                {6, 7, 6, 6, 6, 5, 5, 6},
                {6, 6, 6, 6, 5, 6, 7, 5},
                {6, 6, 6, 6, 5, 6, 5, 7},
                {5, 7, 6, 6, 5, 7, 5, 5},
                {5, 5, 6, 6, 6, 6, 6, 6},
                {6, 6, 7, 6, 6, 7, 6, 6}
        };
        Shipyard.Category[] categories = Shipyard.Category.values();
        ShipyardTechnology[] profiles = ShipyardTechnology.values();
        assertEquals(profiles.length, levels.length);
        for (int profile = 0; profile < profiles.length; profile++) {
            Shipyard yard = profiles[profile].shipyard(true, 8);
            assertEquals(categories.length, levels[profile].length);
            for (int category = 0; category < categories.length; category++) {
                assertEquals(yard.level(categories[category]), levels[profile][category],
                        profiles[profile] + " / " + categories[category]);
            }
        }
        Shipyard civilian = ShipyardTechnology.HAZAT.shipyard(false, 12);
        assertFalse(civilian.canBuild(new Ship(ShipSize.TITAN, 8, true, false)));
        assertFalse(civilian.canBuild(new Ship(ShipSize.TITAN, 8, false, false)));
        assertTrue(civilian.canBuild(new Ship(ShipSize.TITAN, 7, false, false)));
        assertEquals(civilian.constructionDays(new Ship(ShipSize.SHUTTLE, 4, false, false), 12), 19.5);
        expectThrows(IllegalArgumentException.class, () -> new Shipyard(false, 0, Map.of()));
    }

    @Test
    public void designWeaponCostsAndMixedExpansions() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        ShipDesign armed = new ShipDesign(shuttle, List.of(Weapon.LIGHT_BALLISTIC.equipment(false, false)));
        assertEquals(armed.weaponPrice(), 1000.0);
        assertEquals(armed.weaponHp(), 1.0);
        assertEquals(armed.constructionTimeHp(), 1.0);
        assertEquals(armed.price(), 11000.0);

        ShipDesign meson = new ShipDesign(shuttle, List.of(Weapon.LIGHT_MESON.equipment(false, false)));
        assertFalse(meson.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.PRICE));
        assertFalse(meson.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.HULL_HP));
        ShipDesign military = new ShipDesign(new Ship(ShipSize.SHUTTLE, 4, true, false),
                List.of(Weapon.LIGHT_MESON.equipment(false, false)));
        assertTrue(military.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.PRICE));
        assertTrue(military.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.HULL_HP));

        Ship freighter = new Ship(ShipSize.FREIGHTER, 5, false, false);
        Equipment tech4 = ExpansionRules.create(freighter, ExpansionRules.Type.INTERNAL_CARGO, 4, 8).equipment();
        Equipment tech5 = ExpansionRules.create(freighter, ExpansionRules.Type.INTERNAL_CARGO, 5, 8).equipment();
        assertEquals(new ShipDesign(freighter, List.of(tech4, tech5)).usedHp(), 16.0);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(freighter, List.of(tech4, tech4)));
    }
}
