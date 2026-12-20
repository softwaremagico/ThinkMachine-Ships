package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.*;

public class EquipmentTest {
    @Test
    public void sensorsAndTechnology() {
        Equipment radar = EquipmentCatalog.Sensor.RADAR.atLevel(5);
        assertEquals(radar.installedPrice(), 1500.0);
        assertEquals(radar.installedHp(), 1.0);
        expectThrows(IllegalArgumentException.class, () -> EquipmentCatalog.Sensor.RADAR.atLevel(6));
        assertEquals(EquipmentCatalog.Sensor.NEUTRINO.atLevel(10).installedPrice(), 10000.0);
    }

    @Test
    public void miniaturizationAndConstructionTime() {
        Equipment sensor = EquipmentCatalog.Sensor.EMS.atLevel(3).miniaturized();
        assertEquals(sensor.installedHp(), 1.0);
        assertEquals(sensor.installedPrice(), 13000.0);
        assertEquals(sensor.effectiveTechnologyLevel(), 7);
        assertEquals(sensor.constructionTimeHp(), 4.0);
        expectThrows(IllegalArgumentException.class,
                () -> EquipmentCatalog.landingGear(new Ship(ShipSize.TRANSPORT, 4, false, false)).miniaturized());
    }

    @Test
    public void equipmentAndDesignLimits() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        assertEquals(EquipmentCatalog.jumpDrive(shuttle, 2).technologyLevel(), 5);
        assertEquals(EquipmentCatalog.improvedEngines(shuttle, 3).technologyLevel(), 5);
        expectThrows(IllegalArgumentException.class, () -> EquipmentCatalog.Shield.BATTLE.equipment(shuttle));
        expectThrows(IllegalArgumentException.class, () -> EquipmentCatalog.landingGear(
                new Ship(ShipSize.TITAN, 4, false, false)));
        Equipment shield = EquipmentCatalog.Shield.DWARF.equipment(shuttle);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(shuttle, List.of(shield, shield)));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(shuttle,
                List.of(Weapon.LIGHT_MESON.equipment(false, false), shield)));
        ShipDesign design = new ShipDesign(shuttle, List.of(shield, Weapon.LIGHT_LASER.equipment(true, false)));
        assertEquals(design.usedHp(), 3.5);
        assertEquals(design.price(), 18700.0);
        assertFalse(design.canInstallAt(new Shipyard(false, 1, Map.of(Shipyard.Category.SHIELDS, 4))));
    }

    @Test
    public void weaponRestrictions() {
        assertEquals(Weapon.HEAVY_PROJECTILE.equipment(true, false).installedHp(), 8.0);
        assertEquals(Weapon.LIGHT_LASER.equipment(true, false).installedHp(), 1.5);
        expectThrows(IllegalArgumentException.class, () -> Weapon.HEAVY_MESON.equipment(true, false));
        expectThrows(IllegalArgumentException.class, () -> Weapon.LIGHT_LASER.equipment(false, true));
    }

    @Test
    public void civilianLimitsAndSharedShipyard() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 4, false, false);
        ShipDesign armed = new ShipDesign(shuttle, List.of(Weapon.LIGHT_BALLISTIC.equipment(false, false)));
        assertTrue(armed.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.HULL_HP));
        assertTrue(armed.compliesWithCivilianWeaponLimit(ShipDesign.WeaponLimitBasis.PRICE));
        ShipDesign unarmed = new ShipDesign(shuttle, List.of());
        Shipyard yard = ShipyardTechnology.HAZAT.shipyard(true, 4);
        assertEquals(new ShipyardSchedule(yard, List.of(armed)).constructionDays(armed), 11.25);
        assertEquals(new ShipyardSchedule(yard, List.of(armed, unarmed, unarmed)).constructionDays(armed), 15.0);
        expectThrows(IllegalArgumentException.class,
                () -> new ShipyardSchedule(yard, List.of(unarmed, unarmed, unarmed, unarmed, unarmed)));
    }

    @Test
    public void systemDependencies() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 8, true, false);
        Equipment pilot = AutomationCatalog.combatPilot(ship, 3);
        Equipment autopilot = AutomationCatalog.autopilot(4, true, false);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(pilot)));
        assertEquals(new ShipDesign(ship, List.of(pilot, autopilot)).usedHp(), 4.0);
        Equipment spectral = CloakingField.SPECTRAL.equipment(ship, 1);
        Equipment gravitic = CloakingField.GRAVITIC.equipment(ship, 1);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(spectral, gravitic)));
        Ship civilian = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment militaryShield = EquipmentCatalog.Shield.BATTLE.equipment(ship);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(civilian, List.of(militaryShield)));
        Ship titan = new Ship(ShipSize.TITAN, 8, true, false);
        Equipment gear = EquipmentCatalog.landingGear(ship);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(titan, List.of(gear)));
        Equipment shuttleGear = EquipmentCatalog.landingGear(new Ship(ShipSize.SHUTTLE, 8, true, false));
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(shuttleGear)));
        assertEquals(new ShipDesign(ship, List.of(EquipmentCatalog.Armor.COMBAT.equipment(ship).miniaturized()))
                .usedHp(), 8.0);
    }

    @Test
    public void combinedExpansionLimitCannotBeBypassed() {
        Ship ship = new Ship(ShipSize.FREIGHTER, 5, false, false);
        Equipment first = ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 4).equipment();
        Equipment second = ExpansionRules.create(ship, ExpansionRules.Type.INTERNAL_CARGO, 4, 5).equipment();
        assertEquals(new ShipDesign(ship, List.of(first, first)).usedHp(), 8.0);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(first, second)));
        Equipment forged = new Equipment("INTERNAL_CARGO", Shipyard.Category.CONSTRUCTION, 4, 4, 1, false, false, false);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(forged)));
    }

    @Test
    public void combinedAutomationLimitCannotBeBypassed() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 6, false, false);
        Equipment first = EquipmentCatalog.automation(10, 6);
        Equipment second = EquipmentCatalog.automation(5, 6);
        assertEquals(new ShipDesign(ship, List.of(first, second)).usedHp(), 15.0);
        Equipment excessive = EquipmentCatalog.automation(6, 6);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(first, excessive)));
        Equipment forged = new Equipment("Automated systems", Shipyard.Category.AUTOMATION, 6, 5, 1, false, false, false);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(forged)));
    }

    @Test
    public void bayMustFitTheActualCarrier() {
        Ship large = new Ship(ShipSize.LINER, 8, false, false);
        Ship small = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment bay = Bay.equipment(large, Bay.Type.LANDING, Bay.Size.FREIGHTER);
        assertEquals(new ShipDesign(large, List.of(bay)).usedHp(), 12.0);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(small, List.of(bay)));
        Equipment forged = new Equipment(bay.name(), bay.category(), 4, 1, 1, false, false, false);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(large, List.of(forged)));
    }

    @Test
    public void cloakingFieldUsesActualHull() {
        Ship shuttle = new Ship(ShipSize.SHUTTLE, 8, false, false);
        Ship transport = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment small = CloakingField.PHASE.equipment(shuttle, 1);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(transport, List.of(small)));
        Equipment large = CloakingField.PHASE.equipment(transport, 2).miniaturized();
        assertEquals(new ShipDesign(transport, List.of(large)).usedHp(), 4.0);
    }

    @Test
    public void shieldValuesCannotBeForged() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 8, false, false);
        Equipment shield = EquipmentCatalog.Shield.STANDARD.equipment(ship).miniaturized();
        assertEquals(new ShipDesign(ship, List.of(shield)).usedHp(), 6.0);
        Equipment forged = new Equipment("STANDARD", Shipyard.Category.SHIELDS, 6, 1, 1, false, true, false);
        expectThrows(IllegalArgumentException.class, () -> new ShipDesign(ship, List.of(forged)));
    }
}
