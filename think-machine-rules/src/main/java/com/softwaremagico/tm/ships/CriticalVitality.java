package com.softwaremagico.tm.ships;

/**
 * The four critical-vitality penalties shared by every ship regardless of size (manual p. 4).
 * Hit points are expressed as a negative fraction of the maximum hull hit points.
 */
public enum CriticalVitality {
    NORMAL(0, 0),
    MINOR(-1, 0.10),
    LIGHT(-3, 0.25),
    SERIOUS(-6, 0.50),
    CRITICAL(-10, 0.75);

    private final int penalty;
    private final double minimumDamageFraction;

    CriticalVitality(int penalty, double minimumDamageFraction) {
        this.penalty = penalty;
        this.minimumDamageFraction = minimumDamageFraction;
    }

    public int penalty() {
        return penalty;
    }

    /** All ship actions (evasion, firing and sensors) receive this penalty. */
    public int actionPenalty() {
        return penalty;
    }

    public static CriticalVitality at(double remainingHp, double maximumHp) {
        if (!Double.isFinite(remainingHp) || !Double.isFinite(maximumHp) || maximumHp <= 0
                || remainingHp < 0 || remainingHp > maximumHp) {
            throw new IllegalArgumentException("Invalid hull hit points");
        }
        int damagePercent = (int) Math.round((1 - remainingHp / maximumHp) * 100);
        for (CriticalVitality level : new CriticalVitality[] {CRITICAL, SERIOUS, LIGHT, MINOR}) {
            if (damagePercent >= Math.round(level.minimumDamageFraction * 100)) {
                return level;
            }
        }
        return NORMAL;
    }
}
