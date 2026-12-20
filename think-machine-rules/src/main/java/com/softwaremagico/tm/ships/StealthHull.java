package com.softwaremagico.tm.ships;

/** Hull signature treatments. */
public enum StealthHull {
    SIGNATURE_REDUCTION(5, -1, -1),
    LOW_SIGNATURE_COATING(5, -1, 0),
    REFRACTOR(6, -2, 0);

    private final int technology, lightModifier, otherModifier;
    StealthHull(int technology, int lightModifier, int otherModifier) {
        this.technology = technology;
        this.lightModifier = lightModifier;
        this.otherModifier = otherModifier;
    }

    /** A d20 is required only for signature reduction, whose cost is variable. */
    public Equipment equipment(Ship ship, int level, int costRoll) {
        checkLevel(level);
        int dm = java.util.Objects.requireNonNull(ship).size().damageModifier();
        if (this == SIGNATURE_REDUCTION && (costRoll < 1 || costRoll > 20)) {
            throw new IllegalArgumentException("Cost roll must be 1–20");
        }
        double hp = switch (this) {
            case SIGNATURE_REDUCTION -> level * dm / 2.0;
            case LOW_SIGNATURE_COATING -> 0;
            case REFRACTOR -> level * dm;
        };
        double price = switch (this) {
            case SIGNATURE_REDUCTION -> 300.0 * costRoll * dm * level;
            case LOW_SIGNATURE_COATING -> 1000.0 * dm * level;
            case REFRACTOR -> 10000.0 * dm * level;
        };
        return new Equipment(name(), Shipyard.Category.STEALTH, technology, hp, price, false, true, false);
    }

    public int lightSensorModifier(int level) {
        checkLevel(level);
        return lightModifier * level;
    }

    public int otherSensorModifier(int level) {
        checkLevel(level);
        return otherModifier * level;
    }

    public int visualModifier(int level) {
        checkLevel(level);
        return this == REFRACTOR ? -2 * level : 0;
    }

    private void checkLevel(int level) {
        if (level < 1 || (this == SIGNATURE_REDUCTION && level > 3)) {
            throw new IllegalArgumentException("Invalid treatment level");
        }
    }
}
