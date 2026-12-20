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

    public static boolean nanoengineerRepair(int d20, boolean patchAvailable) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return patchAvailable && d20 <= 5;
    }
}
