package com.softwaremagico.tm.ships;

/**
 * The four critical-vitality penalties shared by every ship regardless of size (manual p. 4).
 * The manual does not specify thresholds relating these levels to remaining hull vitality.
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

}
