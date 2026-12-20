package com.softwaremagico.tm.ships;

import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class CrewCombatTest {
    @Test
    public void crewAndAutomation() {
        CrewRules.Requirements crew = CrewRules.minimum(ShipSize.TRANSPORT);
        assertEquals(crew.total(), 20);
        assertEquals(crew.monthlyPay(CrewRules.Quality.VETERAN, 2, true), 446.0);
        assertEquals(CrewRules.minimumAutomatedCrew(20, 6), 5);
        assertEquals(CrewRules.automatedCrew(20, 15, 6), 5);
        expectThrows(IllegalArgumentException.class, () -> CrewRules.automatedCrew(20, 16, 6));
        assertTrue(CrewRules.Quality.NOVICE.advances(4));
        assertFalse(CrewRules.Quality.NOVICE.advances(5));
        expectThrows(IllegalStateException.class, CrewRules.Quality.INEXPERIENCED::payMultiplier);
        CrewRules.Requirements automated = CrewRules.automatedRequirements(ShipSize.TRANSPORT, 15, 6);
        assertEquals(automated.deckhands(), 0);
        assertEquals(automated.navigators(), 0);
        assertEquals(automated.engineers(), 4);
        assertEquals(automated.total(), 5);
        expectThrows(IllegalArgumentException.class,
                () -> CrewRules.automatedRequirements(ShipSize.FREIGHTER, 1, 4));
    }

    @Test
    public void damageAndRepairs() {
        assertEquals(CombatRules.hitLocation(19, false, false), CombatRules.Location.HULL);
        assertEquals(CombatRules.hitLocation(19, false, true), CombatRules.Location.COMPUTERS);
        assertEquals(CombatRules.hitLocation(20, true, true), CombatRules.Location.HULL);
        assertEquals(CombatRules.systemDamage(15, 4), CombatRules.Damage.SERIOUS);
        assertEquals(CombatRules.systemDamage(16, 4), CombatRules.Damage.DESTROYED);
        assertEquals(CombatRules.repairSuccesses(ShipSize.TRANSPORT, CombatRules.Repair.SERIOUS), 100);
        assertEquals(CombatRules.repairPatches(CombatRules.Damage.SERIOUS, 4), 8);
        assertEquals(CombatRules.maximumRepairWorkers(new Ship(ShipSize.TRANSPORT, 4, false, false), true), 8);
    }

    @Test
    public void moreEquipment() {
        Ship ship = new Ship(ShipSize.TRANSPORT, 4, false, false);
        assertEquals(EquipmentCatalog.extendedSupplies(ship, 3).installedHp(), 12.0);
        assertEquals(EquipmentCatalog.extendedSupplies(ship, 3).installedPrice(), 2400.0);
        assertEquals(EquipmentCatalog.aerodynamicHull(ship).installedPrice(), 1600.0);
        assertEquals(EquipmentCatalog.decoys(2).installedHp(), 2.0);
    }
}
