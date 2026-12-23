package com.softwaremagico.tm.ships;

/** Operating figures not tied to an installed-system state. */
public final class OperatingRules {
    private OperatingRules() { }

    public static int evacuationCapacityPerTurn(Ship ship) {
        return Math.multiplyExact(java.util.Objects.requireNonNull(ship).airlocks(), 5);
    }

    /** Crew and passengers have one assault per damage modifier to reach the escape pods. */
    public static int evacuationAssaults(Ship ship) {
        ShipSize size = java.util.Objects.requireNonNull(ship).size();
        return size == ShipSize.SHUTTLE || size == ShipSize.FREIGHTER ? 0 : size.damageModifier();
    }

    /** Extra passengers from cargo space are 10 x DM x INT Carga. */
    public static double overloadedPassengers(Ship ship) {
        java.util.Objects.requireNonNull(ship);
        return 10.0 * ship.size().damageModifier() * ship.cargo();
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

    /** Uses the design's internal cargo, including upgrades, and excludes external cargo. */
    public static double overloadedPassengers(ShipDesign design) {
        java.util.Objects.requireNonNull(design);
        return 10.0 * design.hull().size().damageModifier() * design.internalCargo();
    }

    /** A ship using cargo space for extra passengers relies on ventilation from a breathable atmosphere. */
    public static boolean canSupportOverloadedPassengers(boolean breathableAtmosphere, boolean exteriorOpeningsOpen) {
        return breathableAtmosphere && exteriorOpeningsOpen;
    }
}
