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

    public static long magazineCapacity(int capacityUpgrades) {
        if (capacityUpgrades < 0) {
            throw new IllegalArgumentException("Invalid capacity upgrades");
        }
        return 20L + 10L * capacityUpgrades;
    }

    /** Returns the unused deployment charges after placing this field. */
    public long remainingAmmunition(long available) {
        if (available < ammunitionUsed()) {
            throw new IllegalArgumentException("Insufficient ammunition for the minefield");
        }
        return available - ammunitionUsed();
    }

    public boolean hits(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= areas;
    }

    /** The caller resolves the successful roll's successes using the core game rules. */
    public int impactHits(int d20, int successes) {
        if (successes < 0) {
            throw new IllegalArgumentException("Successes cannot be negative");
        }
        return hits(d20) ? successes : 0;
    }

    /** A densitometer or better is required to detect a minefield. */
    public static boolean canBeDetectedBy(EquipmentCatalog.Sensor sensor) {
        return switch (java.util.Objects.requireNonNull(sensor)) {
            case RADAR, LASER_RADAR, PSYCHIC -> false;
            case DENSITOMETER, INFRARED, EMS, NEUTRINO -> true;
        };
    }

    /** A minefield persists until cleared; heavy losses may reduce its density. */
    public Minefield reduceDensity() {
        if (density == 1) {
            throw new IllegalStateException("A zero-density field is no longer a minefield");
        }
        return new Minefield(areas, density - 1);
    }

    /** Detection requires three successes; density adds a modifier to the sensor roll. */
    public int detectionSuccessesRequired() {
        return 3;
    }
}
