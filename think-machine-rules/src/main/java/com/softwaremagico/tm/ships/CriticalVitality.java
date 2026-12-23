package com.softwaremagico.tm.ships;

/**
 * The four critical-vitality penalties shared by every ship regardless of size (manual p. 2).
 * The manual does not publish percentage thresholds; per project decision they apply to the last four
 * hull vitality points of the ship.
 */
public enum CriticalVitality {
    NORMAL(0),
    MINOR(-1),
    LIGHT(-3),
    SERIOUS(-6),
    CRITICAL(-10);

    private final int penalty;

    CriticalVitality(int penalty) {
        this.penalty = penalty;
    }

    public int penalty() {
        return penalty;
    }

    /** All ship actions (evasion, firing and sensors) receive this penalty. */
    public int actionPenalty() {
        return penalty;
    }

    /** Remaining vitality points (1-4) map to the last four critical levels; 0 or more means normal. */
    public static CriticalVitality forRemainingVitality(int remaining) {
        if (remaining > 4) {
            return NORMAL;
        }
        return switch (remaining) {
            case 4 -> MINOR;
            case 3 -> LIGHT;
            case 2 -> SERIOUS;
            case 1, 0 -> CRITICAL;
            default -> throw new IllegalArgumentException("Invalid remaining vitality: " + remaining);
        };
    }

    /** Convenience for a ship with a known maximum vitality. */
    public static CriticalVitality forDamage(double maxVitality, double damageTaken) {
        if (!Double.isFinite(maxVitality) || maxVitality <= 0 || !Double.isFinite(damageTaken) || damageTaken < 0) {
            throw new IllegalArgumentException("Invalid vitality or damage");
        }
        double remaining = maxVitality - damageTaken;
        int remainingPoints = remaining <= 0 ? 0 : (int) Math.ceil(remaining);
        return forRemainingVitality(remainingPoints);
    }
}
