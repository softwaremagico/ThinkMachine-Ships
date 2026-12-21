package com.softwaremagico.tm.ships;

/** Durability and range of probes and buoys from the sensor section. */
public final class RemoteSystems {
    private RemoteSystems() { }

    public record Probe(int vitality, int armor, int minimumRangeAu, int maximumRangeAu) { }
    public static final Probe PROBE = new Probe(1, 1, 10, 20);

    public record Buoy(int vitality, int armor, int rangeAu) { }
    public static final Buoy BUOY = new Buoy(2, 2, 20);

    /** Two weeks of supplies are included in the standard ship equipment. */
    public static final int STANDARD_SUPPLY_WEEKS = 2;

    /** Active ECM can be detected instantly by enemy sensors. */
    public static boolean ecmDetectable() {
        return true;
    }
}
