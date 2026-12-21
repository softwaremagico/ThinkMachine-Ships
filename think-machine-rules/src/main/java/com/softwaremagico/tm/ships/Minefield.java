package com.softwaremagico.tm.ships;

/** A minefield with a uniform density across the mined areas. */
public record Minefield(int areas, int density) {
    public Minefield {
        if (areas < 1 || areas > 20 || density < 1) {
            throw new IllegalArgumentException("Areas must be 1–20 and density positive");
        }
    }

    public long ammunitionUsed() { return (long) areas * density; }
    public long damageDicePerHit() { return 2L * density; }
    public int detectionModifier() { return density; }

    public boolean hits(int d20) {
        return impactHits(d20) > 0;
    }

    /** Number of separate impacts suffered when passing through the mined areas. */
    public int impactHits(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= areas ? Math.max(1, areas / d20) : 0;
    }

    /** A densitometer or better is required to detect a minefield. */
    public static boolean canBeDetectedBy(EquipmentCatalog.Sensor sensor) {
        return java.util.Objects.requireNonNull(sensor).ordinal()
                >= EquipmentCatalog.Sensor.DENSITOMETER.ordinal();
    }

    /** A minefield persists until cleared; heavy losses may reduce its density. */
    public Minefield afterShipsDestroyed(int destroyedShips) {
        if (destroyedShips < 0) {
            throw new IllegalArgumentException("Invalid ship count");
        }
        return new Minefield(areas, Math.max(1, density - destroyedShips / 10));
    }

    /** A sensor roll needs three successes plus one per density level. */
    public int detectionSuccessesRequired() {
        return 3 + density;
    }
}
