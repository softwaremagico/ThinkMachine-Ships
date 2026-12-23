package com.softwaremagico.tm.ships;

/** Escape pod statistics from the construction table. */
public enum EscapePod {
    SINGLE(1, 1, 2, 4, 0.5, 500),
    MEDIUM(4, 2, 4, 5, 2, 2000),
    LIFEBOAT(8, 2, 6, 6, 4, 5000);

    /** Distance in DTJ at which an emergency beacon forces ships out of sublight. */
    public static final double BEACON_RANGE_DTJ = 0.25;

    private final int passengers, armor, vitality, tech, price;
    private final double hp;
    EscapePod(int passengers, int armor, int vitality, int tech, double hp, int price) {
        this.passengers = passengers;
        this.armor = armor;
        this.vitality = vitality;
        this.tech = tech;
        this.hp = hp;
        this.price = price;
    }

    public int passengers() { return passengers; }
    public int armor() { return armor; }
    public int vitality() { return vitality; }
    public int speedPercent() { return 4; }

    public static boolean beaconInterruptsSublight(boolean emitting, double distanceDtj) {
        if (!Double.isFinite(distanceDtj) || distanceDtj < 0) {
            throw new IllegalArgumentException("Invalid distance");
        }
        return emitting && distanceDtj <= BEACON_RANGE_DTJ;
    }

    /** The lifeboat carries one month, rather than one week, of supplies. */
    public String suppliesDuration() { return this == LIFEBOAT ? "1 month" : "1 week"; }
    public Equipment equipment() {
        return new Equipment(name(), Shipyard.Category.CONSTRUCTION, tech, hp, price, false, true, false);
    }
}
