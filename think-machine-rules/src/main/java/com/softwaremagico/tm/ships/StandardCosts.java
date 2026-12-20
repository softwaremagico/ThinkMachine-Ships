package com.softwaremagico.tm.ships;

/** Operating costs stated in the standard-costs section. */
public final class StandardCosts {
    private StandardCosts() { }

    public static double food(int people, double days) {
        if (people < 0 || !Double.isFinite(days) || days < 0) {
            throw new IllegalArgumentException("Invalid people or days");
        }
        return people * days / 5;
    }

    public static int jumpMap(int level) {
        if (level < 1 || level > 4) {
            throw new IllegalArgumentException("Map level must be 1–4");
        }
        return level * 100;
    }

    public static int buoy(int sensorCost) {
        if (sensorCost < 0) {
            throw new IllegalArgumentException("Invalid sensor cost");
        }
        return Math.addExact(300, sensorCost);
    }

    /** Probe price uses the stated 10 AU baseline and 2 AU increments. */
    public static int probe(int sensorCost, int rangeAu, boolean returnTrip) {
        if (sensorCost < 0 || rangeAu < 10 || rangeAu % 2 != 0) {
            throw new IllegalArgumentException("Invalid sensor cost or probe range");
        }
        int extra = (rangeAu - 10) / 2;
        return Math.addExact(Math.addExact(50, sensorCost),
                Math.addExact(returnTrip ? 150 : 0, Math.multiplyExact(extra, returnTrip ? 80 : 20)));
    }
}
