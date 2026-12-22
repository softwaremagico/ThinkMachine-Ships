package com.softwaremagico.tm.ships;

/** Damage produced by the detonator quantum and the hull electrification system. */
public final class Explosives {
    private static final int DIE_AVERAGE = 7;

    private Explosives() { }

    /** 12D x DM, losing one die per distance increment of 15 m x DM. */
    public static long quantumDetonatorDamageDice(int damageModifier, int distanceMeters) {
        if (damageModifier < 1 || distanceMeters < 0) {
            throw new IllegalArgumentException("Invalid damage modifier or distance");
        }
        return Math.max(0L, 12L * damageModifier - distanceMeters / (15L * damageModifier));
    }

    /** Convenience estimate assuming seven damage per die; resolve dice externally for actual damage. */
    public static int quantumDetonatorAverageDamage(int damageModifier, int distanceMeters) {
        return Math.toIntExact(Math.multiplyExact(quantumDetonatorDamageDice(damageModifier, distanceMeters),
                DIE_AVERAGE));
    }

    /** Ten dice against boarding personnel, two dice against ships; shields are ignored. */
    public static int hullElectrificationAverageDamage(boolean againstShip) {
        return (againstShip ? 2 : 10) * DIE_AVERAGE;
    }

    public static boolean quantumDetonatorActivates(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= 13;
    }
}
