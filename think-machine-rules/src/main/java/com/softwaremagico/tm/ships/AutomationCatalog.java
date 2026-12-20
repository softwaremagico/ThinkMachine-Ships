package com.softwaremagico.tm.ships;

/** Automation systems with explicit technology and skill ranges. */
public final class AutomationCatalog {
    private AutomationCatalog() { }

    public static Equipment autoGunner(int skill, double weaponHp) {
        int tech = technology(skill, 4, 8, 12, 14);
        if (!Double.isFinite(weaponHp) || weaponHp <= 0) {
            throw new IllegalArgumentException("Invalid weapon HP");
        }
        return item("Auto gunner", tech, 1, 100 * weaponHp * skill);
    }

    public static Equipment combatPilot(Ship ship, int skill) {
        int tech = technology(skill, 3, 7, 10, 13);
        return item("Combat pilot", tech, 2, 300.0 * java.util.Objects.requireNonNull(ship).size().damageModifier() * skill);
    }

    public static Equipment dataAnalyst(int skill) {
        int tech = technology(skill, 1, 7, 10, 13);
        return item("Data analyst", tech, 1, 50.0 * skill);
    }

    /** The autopilot has no specified technology level in the manual. */
    public static Equipment autopilot(int technologyLevel, boolean normal, boolean emergency) {
        if (technologyLevel < 4 || technologyLevel > 8 || (!normal && !emergency)) {
            throw new IllegalArgumentException("Invalid autopilot configuration");
        }
        return item("Autopilot", technologyLevel, 2, normal && emergency ? 1500 : 1000);
    }

    /** The mapping computer has no specified technology level in the manual. */
    public static Equipment mapper(int technologyLevel, boolean preprogrammed) {
        if (technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Invalid technology level");
        }
        return item("Mapper", technologyLevel, 1, 2000 + (preprogrammed ? 200 : 0));
    }

    private static Equipment item(String name, int tech, double hp, double price) {
        return new Equipment(name, Shipyard.Category.AUTOMATION, tech, hp, price, false, false, false);
    }

    private static int technology(int skill, int min, int max4, int max5, int max6) {
        if (skill < min || skill > max6) {
            throw new IllegalArgumentException("Skill outside permitted range");
        }
        return skill <= max4 ? 4 : skill <= max5 ? 5 : 6;
    }
}
