package com.softwaremagico.tm.ships;

/** Monitor hull figures that the manual actually supplies; it has no published damage modifier. */
public record MonitorHull(int technologyLevel, boolean station) {
    private static final int[] HP = {2400, 3000, 3600, 4500, 6000};
    private static final double[] PRICE_MULTIPLIERS = {0.5, 1, 1.5, 2, 3};

    public MonitorHull {
        if (technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Technology level must be between 4 and 8");
        }
    }

    public int crew() { return 3000; }
    public int passengers() { return station ? 6000 : 3000; }
    public double hp() { return HP[technologyLevel - 4] * (station ? 1.5 : 1); }
    public double basePrice() { return 200000000.0 * PRICE_MULTIPLIERS[technologyLevel - 4]; }

    /** Vitality, damage modifier, cargo, maneuver, speed and hit modifier are not in the table. */
}
