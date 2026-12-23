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
    public record RecoveredSystem(CombatRules.Damage damage, CombatRules.Damage repairFloor, int partsLevels) {
        public RecoveredSystem {
            java.util.Objects.requireNonNull(damage);
            java.util.Objects.requireNonNull(repairFloor);
            if (repairFloor.ordinal() > damage.ordinal() || partsLevels < 0
                    || (partsLevels > 0 && damage != CombatRules.Damage.DESTROYED)) {
                throw new IllegalArgumentException("Invalid recovered system");
            }
        }

        /** Apply a completed repair to this component without erasing permanent damage. */
        public RecoveredSystem finishRepair(RepairProgress progress, int availablePatches) {
            if (progress.damage() != damage || damage.ordinal() <= repairFloor.ordinal()) {
                throw new IllegalStateException("Repair cannot reduce this damage grade");
            }
            return new RecoveredSystem(progress.finish(availablePatches), repairFloor, partsLevels);
        }
    }

    public record Cannibalization(SystemDamageState remainingSystem, Patch category, int patches, int hours) { }
    public record NanoRepair(SystemDamageState system, int patchesUsed) { }
    public record NanoHullRepair(int damageRemaining, int patchesUsed) { }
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

    /** Each newly inflicted damage grade yields one patch and takes one hour. */
    public static Cannibalization cannibalize(SystemEffects.System system, SystemDamageState state, int levels) {
        Patch category = patchFor(system);
        if (levels < 1 || levels > CombatRules.Damage.DESTROYED.ordinal() - state.grade().ordinal()) {
            throw new IllegalArgumentException("Cannot dismantle that many system grades");
        }
        SystemDamageState remaining = state;
        for (int level = 0; level < levels; level++) {
            remaining = remaining.damageOneGrade();
        }
        return new Cannibalization(remaining, category, levels, levels);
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

    /** A successful nanoengineer roll repairs one grade and consumes one matching patch. */
    public static NanoRepair nanoengineerRepair(SystemDamageState system, int d20, int matchingPatches) {
        if (matchingPatches < 0) {
            throw new IllegalArgumentException("Invalid patch count");
        }
        boolean success = nanoengineerRepair(d20, matchingPatches > 0);
        CombatRules.Damage damage = system.grade();
        if (!success || damage == CombatRules.Damage.INTACT || damage == CombatRules.Damage.DESTROYED) {
            return new NanoRepair(system, 0);
        }
        return new NanoRepair(system.repairOneGrade(), 1);
    }

    /** Exactly one roll is supplied per lost hull vitality point; each repair consumes one patch. */
    public static NanoHullRepair nanoengineerHullRepair(int lostVitality, int matchingPatches, int... rolls) {
        if (lostVitality < 0 || rolls.length != lostVitality) {
            throw new IllegalArgumentException("Expected one roll per lost hull vitality point");
        }
        int restored = OperatingRules.nanobotRepairCapacity(rolls, matchingPatches);
        return new NanoHullRepair(lostVitality - restored, restored);
    }
}
