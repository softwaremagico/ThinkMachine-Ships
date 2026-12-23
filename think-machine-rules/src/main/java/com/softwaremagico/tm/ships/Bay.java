package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Construction and landing bay dimensions, including the personal-vehicle category. */
public final class Bay {
    public enum Size { VEHICLE, SHUTTLE, FREIGHTER, TRANSPORT, HEAVY_FREIGHTER }
    public enum Type { CONSTRUCTION, LANDING }

    private static final int[] BUILD_HP = {6, 12, 24, 48, 96};
    private static final int[] BUILD_TECH = {4, 5, 6, 7, 8};
    private static final int[] BUILD_CREW = {2, 10, 25, 50, 100};
    private static final int[] BUILD_PRICE = {10000, 20000, 40000, 60000, 150000};
    private static final int[] LAND_HP = {3, 6, 12, 24, 48};
    private static final int[] LAND_TECH = {4, 4, 4, 5, 6};
    private static final int[] LAND_PRICE = {4000, 8000, 16000, 32000, 64000};

    private Bay() { }

    public static Equipment equipment(Ship carrier, Type type, Size size) {
        Objects.requireNonNull(carrier);
        Objects.requireNonNull(type);
        int index = Objects.requireNonNull(size).ordinal();
        int carrierIndex = carrier.size().ordinal() + 1;
        if (index > carrierIndex - (carrier.station() ? 0 : 2)) {
            throw new IllegalArgumentException("Bay is too large for carrier");
        }
        boolean construction = type == Type.CONSTRUCTION;
        return new Equipment(type + " bay " + size, Shipyard.Category.CONSTRUCTION,
                (construction ? BUILD_TECH : LAND_TECH)[index],
                (construction ? BUILD_HP : LAND_HP)[index],
                (construction ? BUILD_PRICE : LAND_PRICE)[index], false, false, false);
    }

    public static int constructionWorkers(Size size) {
        return BUILD_CREW[Objects.requireNonNull(size).ordinal()];
    }

    /** Checks whether a construction bay can start a project with the available crew and supplies. */
    public static boolean canStartConstruction(Size bay, Size craft, int craftTechnology,
                                               int buildingShipyardTechnology, int trainedWorkers,
                                               boolean suppliesAvailable) {
        Objects.requireNonNull(bay);
        Objects.requireNonNull(craft);
        if (craftTechnology < 4 || craftTechnology > 8 || buildingShipyardTechnology < 4
                || buildingShipyardTechnology > 8 || trainedWorkers < 0) {
            throw new IllegalArgumentException("Invalid construction project");
        }
        return craft.ordinal() <= bay.ordinal()
                && craftTechnology <= buildingShipyardTechnology
                && trainedWorkers >= constructionWorkers(bay)
                && suppliesAvailable;
    }

    /**
     * One ship of the bay size or two per size step below it, with landing gear.
     * Manual example: a Freighter/Escort-sized bay accommodates 2 Shuttles/Fighters
     * or 4 personal vehicles when they carry landing gear.
     */
    public static int landingCapacity(Size bay, Size craft, boolean landingGear) {
        int difference = Objects.requireNonNull(bay).ordinal() - Objects.requireNonNull(craft).ordinal();
        if (difference < 0 || (difference > 0 && !landingGear)) {
            return 0;
        }
        return 1 << difference;
    }
}
