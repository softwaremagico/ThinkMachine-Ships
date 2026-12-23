package com.softwaremagico.tm.ships;

/** Repair materials and recovery outcomes. */
public final class RecoveryRules {
    public enum Patch {
        MECHANICS(30), ELECTRONICS(50), HIGH_TECH(100);
        private final int price;
        Patch(int price) { this.price = price; }
        public int price() { return price; }
        public double tons(int amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("Invalid quantity");
            }
            return amount / 2.0;
        }
    }

    public enum Salvage { INTACT, LIGHT_DAMAGE, MEDIUM_DAMAGE, SERIOUS_DAMAGE, PARTS, VAPORIZED }
    /** Replacement parts are reported in levels; a recovered system can have a permanent damage floor. */
    public record RecoveredSystem(CombatRules.Damage damage, CombatRules.Damage repairFloor, int partsLevels) { }
    private RecoveryRules() { }

    public static Salvage salvage(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return switch (d20) {
            case 1 -> Salvage.INTACT;
            case 2 -> Salvage.LIGHT_DAMAGE;
            case 3 -> Salvage.MEDIUM_DAMAGE;
            case 4 -> Salvage.SERIOUS_DAMAGE;
            case 5 -> Salvage.PARTS;
            default -> Salvage.VAPORIZED;
        };
    }

    public static RecoveredSystem recover(CombatRules.Damage previousDamage, int d20) {
        java.util.Objects.requireNonNull(previousDamage);
        Salvage outcome = salvage(d20);
        if (outcome == Salvage.PARTS || outcome == Salvage.VAPORIZED) {
            return new RecoveredSystem(CombatRules.Damage.DESTROYED, CombatRules.Damage.DESTROYED,
                    outcome == Salvage.PARTS ? 1 : 0);
        }
        CombatRules.Damage[] grades = CombatRules.Damage.values();
        CombatRules.Damage damage = grades[Math.min(previousDamage.ordinal() + outcome.ordinal(),
                CombatRules.Damage.DESTROYED.ordinal())];
        CombatRules.Damage floor = damage == CombatRules.Damage.DESTROYED ? damage
                : outcome.ordinal() >= Salvage.MEDIUM_DAMAGE.ordinal() ? CombatRules.Damage.LIGHT
                : CombatRules.Damage.INTACT;
        return new RecoveredSystem(damage, floor, 0);
    }

    /** Skill category required by each damaged system's repair table entry. */
    public static Patch patchFor(SystemEffects.System system) {
        return switch (java.util.Objects.requireNonNull(system)) {
            case ENGINES, JUMP_DRIVE -> Patch.HIGH_TECH;
            case CARGO, MANEUVER_THRUSTERS -> Patch.MECHANICS;
            default -> Patch.ELECTRONICS;
        };
    }

    /** A functional system yields one patch per suffered damage level. */
    public static int cannibalizedPatches(CombatRules.Damage damage) {
        return switch (java.util.Objects.requireNonNull(damage)) {
            case INTACT -> 0;
            case LIGHT -> 1;
            case MEDIUM -> 2;
            case SERIOUS -> 3;
            case DESTROYED -> throw new IllegalArgumentException("A destroyed system yields no patches");
        };
    }

    /** Critical points are repaired automatically when serious damage is restored. */
    public static boolean criticalPointsRepaired(CombatRules.Damage previous, CombatRules.Damage repaired) {
        return java.util.Objects.requireNonNull(previous) == CombatRules.Damage.SERIOUS
                && java.util.Objects.requireNonNull(repaired) == CombatRules.Damage.MEDIUM;
    }

    public static boolean nanoengineerRepair(int d20, boolean patchAvailable) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return patchAvailable && d20 <= 5;
    }
}
