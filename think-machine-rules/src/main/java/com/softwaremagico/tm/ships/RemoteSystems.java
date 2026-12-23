package com.softwaremagico.tm.ships;

/** Durability and range of probes and buoys from the sensor section. */
public final class RemoteSystems {
    private RemoteSystems() { }

    public record Probe(int vitality, int armor, int minimumRangeAu, int maximumRangeAu) { }
    public static final Probe PROBE = new Probe(1, 1, 10, 20);
    public static final int PROBE_SPEED_PERCENT = 20;
    public static final int LAUNCHER_CAPACITY = 1;

    public record Buoy(int vitality, int armor, int rangeAu) { }
    public static final Buoy BUOY = new Buoy(2, 2, 20);

    /** A probe uses the maximum detection tier of its installed sensor when reporting. */
    public static int probeDetectionLevel(EquipmentCatalog.Sensor sensor) {
        return SensorRules.maxDetectionLevel(sensor, false);
    }

    /** Each leg of a buoy chain must be within transmission range. */
    public static boolean canRelay(double... legDistancesAu) {
        if (legDistancesAu.length == 0) {
            throw new IllegalArgumentException("A relay requires at least one transmission");
        }
        boolean withinRange = true;
        for (double distance : legDistancesAu) {
            if (!Double.isFinite(distance) || distance < 0) {
                throw new IllegalArgumentException("Invalid relay distance");
            }
            withinRange &= distance <= BUOY.rangeAu();
        }
        return withinRange;
    }

    /** Two weeks of supplies are included in the standard ship equipment. */
    public static final int STANDARD_SUPPLY_WEEKS = 2;

    /** Active ECM can be detected instantly by enemy sensors. */
    public static boolean ecmDetectable() {
        return true;
    }
}
