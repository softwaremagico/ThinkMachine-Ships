package com.softwaremagico.tm.ships;

/** Expandable systems, retaining the level used to determine the maximum capacity. */
public final class ExpansionRules {
    public enum Type { INTERNAL_CARGO, EXTERNAL_CARGO, PASSENGERS, REINFORCED_HULL }
    public record Expansion(Type type, int technologyLevel, int hp, Equipment equipment) { }
    private static final int[] INTERNAL = {5, 10, 15, 20, 30};
    private static final int[] EXTERNAL = {10, 15, 20, 25, 30};
    private static final int[] PASSENGERS = {10, 15, 20, 25, 30};

    private ExpansionRules() { }

    public static Expansion create(Ship ship, Type type, int technology, int hp) {
        java.util.Objects.requireNonNull(ship);
        java.util.Objects.requireNonNull(type);
        if (technology < 4 || technology > 8 || hp < 1 || (type == Type.REINFORCED_HULL && technology < 5)) {
            throw new IllegalArgumentException("Invalid expansion");
        }
        int index = technology - 4;
        double base = switch (type) {
            case INTERNAL_CARGO, EXTERNAL_CARGO -> ship.cargo();
            case PASSENGERS -> ship.passengers();
            case REINFORCED_HULL -> ship.vitality();
        };
        double added = switch (type) {
            case INTERNAL_CARGO -> hp * 10.0;
            case EXTERNAL_CARGO -> hp * 20.0;
            case PASSENGERS -> hp * 5.0;
            case REINFORCED_HULL -> hp;
        };
        double maximum = switch (type) {
            case INTERNAL_CARGO -> base * INTERNAL[index];
            case EXTERNAL_CARGO -> base * EXTERNAL[index];
            case PASSENGERS -> base * PASSENGERS[index];
            case REINFORCED_HULL -> base * (1 + (technology - 4) * 0.5);
        };
        if (base + added > maximum) {
            throw new IllegalArgumentException("Expansion exceeds technology limit");
        }
        Shipyard.Category category = type == Type.PASSENGERS
                ? Shipyard.Category.LIFE_SUPPORT : Shipyard.Category.CONSTRUCTION;
        Equipment equipment = new Equipment(type.name(), category, technology, hp,
                hp * (type == Type.PASSENGERS ? 1200.0 : 500.0), false, false, false);
        return new Expansion(type, technology, hp, equipment);
    }

    /** Validates a combined quantity rather than allowing repeated expansions to bypass the limit. */
    public static Expansion combine(Ship ship, Type type, int technology, int... quantities) {
        java.util.Objects.requireNonNull(quantities);
        int total = 0;
        for (int quantity : quantities) {
            if (quantity < 1) {
                throw new IllegalArgumentException("Every expansion must use positive HP");
            }
            total = Math.addExact(total, quantity);
        }
        return create(ship, type, technology, total);
    }
}
