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
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= areas;
    }
}
