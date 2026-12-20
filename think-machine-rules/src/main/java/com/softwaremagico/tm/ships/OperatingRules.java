package com.softwaremagico.tm.ships;

/** Operating figures not tied to an installed-system state. */
public final class OperatingRules {
    private OperatingRules() { }

    public static int evacuationCapacityPerTurn(Ship ship) {
        return Math.multiplyExact(java.util.Objects.requireNonNull(ship).airlocks(), 5);
    }

    public static int bestJumpMapBonus(int... levels) {
        java.util.Objects.requireNonNull(levels);
        int best = 0;
        for (int level : levels) {
            if (level < 1 || level > 4) {
                throw new IllegalArgumentException("Map level must be 1–4");
            }
            best = Math.max(best, level);
        }
        return best;
    }

    public static int nanobotRepairCapacity(int[] rolls, int patches) {
        java.util.Objects.requireNonNull(rolls);
        if (patches < 0) {
            throw new IllegalArgumentException("Invalid patch count");
        }
        int successful = 0;
        for (int roll : rolls) {
            if (RecoveryRules.nanoengineerRepair(roll, true)) {
                successful++;
            }
        }
        return Math.min(successful, patches);
    }

    public static int overloadedPassengers(Ship ship, int internalCargoUnits) {
        if (internalCargoUnits < 0) {
            throw new IllegalArgumentException("Invalid internal cargo");
        }
        return Math.multiplyExact(Math.multiplyExact(10, java.util.Objects.requireNonNull(ship).size().damageModifier()),
                internalCargoUnits);
    }
}
