package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Sustained repair of a single damaged system. Destroyed systems require replacement. */
public record RepairProgress(ShipSize size, CombatRules.Damage damage, int successes) {
    public RepairProgress {
        Objects.requireNonNull(size);
        Objects.requireNonNull(damage);
        if (damage == CombatRules.Damage.INTACT || damage == CombatRules.Damage.DESTROYED || successes < 0
                || successes > required(size, damage)) {
            throw new IllegalArgumentException("Invalid repair progress");
        }
    }

    public static RepairProgress start(ShipSize size, CombatRules.Damage damage) {
        return new RepairProgress(size, damage, 0);
    }

    public int requiredSuccesses() { return required(size, damage); }

    public RepairProgress work(int successesRolled, boolean criticalSuccess) {
        return work(successesRolled, criticalSuccess, true);
    }

    /** The caller resolves the roll, including any difficulty modifier, before supplying successes. */
    public RepairProgress work(int successesRolled, boolean criticalSuccess, boolean properTools) {
        if (successesRolled < 0) {
            throw new IllegalArgumentException("Successes cannot be negative");
        }
        long gained = (long) successesRolled * (criticalSuccess ? 2 : 1);
        return new RepairProgress(size, damage, (int) Math.min(requiredSuccesses(), successes + gained));
    }

    /** Apply this modifier to the skill roll, not to the successes resulting from it. */
    public static int toolDifficultyModifier(boolean properTools) {
        return properTools ? 0 : -6;
    }

    public RepairProgress interrupted() { return new RepairProgress(size, damage, 0); }
    public boolean complete() { return successes >= requiredSuccesses(); }
    public int requiredPatches() { return CombatRules.repairPatches(damage, size.damageModifier()); }

    /** The first two hull damage points weld without spare parts. */
    public int requiredPatches(boolean hull, int hullDamagePoints) {
        if (hullDamagePoints < 0) {
            throw new IllegalArgumentException("Invalid damage points");
        }
        if (!hull) {
            return requiredPatches();
        }
        if (hullDamagePoints <= 2) {
            return 0;
        }
        return CombatRules.repairPatches(damage, size.damageModifier());
    }

    public CombatRules.Damage finish(int availablePatches) {
        return finish(availablePatches, false, -1);
    }

    public CombatRules.Damage finish(int availablePatches, boolean hull, int hullDamagePoints) {
        int patches = hullDamagePoints < 0 ? requiredPatches() : requiredPatches(hull, hullDamagePoints);
        if (!complete() || availablePatches < patches) {
            throw new IllegalStateException("Repair requires more work or patches");
        }
        return CombatRules.Damage.values()[damage.ordinal() - 1];
    }

    private static int required(ShipSize size, CombatRules.Damage damage) {
        return CombatRules.repairSuccesses(size, switch (damage) {
            case LIGHT -> CombatRules.Repair.LIGHT;
            case MEDIUM -> CombatRules.Repair.MEDIUM;
            case SERIOUS -> CombatRules.Repair.SERIOUS;
            default -> throw new IllegalArgumentException("Invalid damage");
        });
    }
}
