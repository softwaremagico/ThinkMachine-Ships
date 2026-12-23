package com.softwaremagico.tm.ships;

/** Navigation and transportation formulas from chapter 6. */
public final class NavigationRules {
    public enum NavigationResult { CRITICAL_SUCCESS, SUCCESS, FAILURE, CRITICAL_FAILURE }
    public enum Direction { NORTH, SOUTH, EAST, WEST, UP, DOWN, AHEAD, BEHIND }
    public enum MessageDelivery { LETTER, SMALL_PACKAGE, RADIO_DATA }
    public enum Cabin {
        CARGO(0.5), DORMITORY(1), CABIN(2), SUITE(4);
        private final double multiplier;
        Cabin(double multiplier) { this.multiplier = multiplier; }
    }

    public enum TransportSize {
        VEHICLE(100, 25), SHUTTLE(200, 100), FREIGHTER(500, 250),
        TRANSPORT(1500, 750), HEAVY_FREIGHTER(3000, 1500);
        private final int jumpPrice, dayPrice;
        TransportSize(int jumpPrice, int dayPrice) {
            this.jumpPrice = jumpPrice;
            this.dayPrice = dayPrice;
        }
        public int jumpPrice() { return jumpPrice; }
        public double sublightPrice(double days) {
            requireNonNegative(days);
            return dayPrice * days;
        }
    }

    private NavigationRules() { }

    /** Continuous formula underlying the rounded travel-time table. */
    public static double travelDays(double daysAtTenPercent, double speedPercent) {
        requireNonNegative(daysAtTenPercent);
        if (!Double.isFinite(speedPercent) || speedPercent <= 0) {
            throw new IllegalArgumentException("Speed must be positive");
        }
        return daysAtTenPercent * 10 / speedPercent;
    }

    public static double combatNavigationSuccesses(double travelDays) {
        requireNonNegative(travelDays);
        return 15 * travelDays;
    }

    public static int emergencyMiniJumpSuccesses() { return 10; }

    /** A Navicom records one route per level. */
    public static int navicomRouteCapacity(int level) {
        EquipmentCatalog.navicom(level);
        return level;
    }

    /** Jump-map bonuses do not stack and do not apply to Navicom routes or emergency jumps. */
    public static int navigationBonus(int[] mapLevels, int navicomLevel, boolean storedRoute, boolean emergency) {
        int map = mapLevels == null ? 0 : OperatingRules.bestJumpMapBonus(mapLevels);
        if (navicomLevel < 0 || navicomLevel > 4) {
            throw new IllegalArgumentException("Navicom level must be 0-4");
        }
        return (storedRoute || emergency ? 0 : map) + navicomLevel;
    }

    /** A critical failure has narrative consequences and no specified speed. */
    public static int adjustedSublightSpeed(int speedPercent, NavigationResult result) {
        if (speedPercent < 0) {
            throw new IllegalArgumentException("Invalid speed");
        }
        return switch (java.util.Objects.requireNonNull(result)) {
            case CRITICAL_SUCCESS -> Math.addExact(speedPercent, 2);
            case SUCCESS -> speedPercent;
            case FAILURE -> Math.max(0, speedPercent - 2);
            case CRITICAL_FAILURE -> throw new IllegalArgumentException("Critical failure has no specified speed");
        };
    }

    /** Docked ships are protected by the station's shields. */
    public static boolean dockingProvidesProtection() {
        return true;
    }

    /** Damage bypasses armor and shields. A critical failure destroys the ship instead. */
    public static int emergencyJumpHullDamage(int roll, int humanity, boolean criticalFailure) {
        if (roll < 1 || roll > 20 || humanity < 1 || humanity > 20 || criticalFailure) {
            throw new IllegalArgumentException("Invalid roll or destructive critical failure");
        }
        return Math.max(0, roll - humanity);
    }

    public static double passengerSublightPrice(double standardDays, Cabin cabin) {
        requireNonNegative(standardDays);
        return 10 * standardDays * java.util.Objects.requireNonNull(cabin).multiplier;
    }

    public static double passengerJumpPrice(Cabin cabin) {
        return 20 * java.util.Objects.requireNonNull(cabin).multiplier;
    }

    /** A passage contract covers the dormitory and loses one covered day per companion. */
    public static int passageContractCoveredDays(int contractLevel, int companions, Cabin cabin) {
        if (contractLevel < 0 || companions < 0) {
            throw new IllegalArgumentException("Invalid contract level or companion count");
        }
        return java.util.Objects.requireNonNull(cabin) == Cabin.DORMITORY
                ? Math.max(0, contractLevel - companions) : 0;
    }

    public static boolean passageContractCoversJump(int contractLevel, Cabin cabin) {
        if (contractLevel < 1) {
            throw new IllegalArgumentException("A valid passage contract is required");
        }
        return java.util.Objects.requireNonNull(cabin) == Cabin.DORMITORY;
    }

    public static double stationDockingPrice(Ship ship, double days, boolean landingBay) {
        requireNonNegative(days);
        return java.util.Objects.requireNonNull(ship).size().damageModifier() * days * (landingBay ? 20 : 5);
    }

    public static double messagePrice(int jumps, double travelDaysToMeeting, boolean packageDelivery, boolean radio) {
        if (jumps < 0) {
            throw new IllegalArgumentException("Jumps cannot be negative");
        }
        requireNonNegative(travelDaysToMeeting);
        return 2 * (jumps + travelDaysToMeeting) * (packageDelivery ? 2 : 1) * (radio ? 3 : 1);
    }

    /** The manual lists three distinct delivery modes, each with its own multiplier. */
    public static double messagePrice(int jumps, double travelDaysToMeeting, MessageDelivery delivery) {
        double letterPrice = messagePrice(jumps, travelDaysToMeeting, false, false);
        return letterPrice * switch (java.util.Objects.requireNonNull(delivery)) {
            case LETTER -> 1;
            case SMALL_PACKAGE -> 2;
            case RADIO_DATA -> 3;
        };
    }

    /** Physical delivery usually takes as many days as the price in phoenix. */
    public static double messageDays(int jumps, double travelDaysToMeeting, MessageDelivery delivery) {
        return delivery == MessageDelivery.RADIO_DATA ? radioMessageDays(travelDaysToMeeting, jumps)
                : messagePrice(jumps, travelDaysToMeeting, delivery);
    }

    /** Radio transmission time in days: (12h x DTJ) + (12h x jumps). */
    public static double radioMessageDays(double travelDaysToMeeting, int jumps) {
        requireNonNegative(travelDaysToMeeting);
        if (jumps < 0) {
            throw new IllegalArgumentException("Jumps cannot be negative");
        }
        return (travelDaysToMeeting + jumps) / 2.0;
    }

    /** Personal jump keys rented from the Auriga guild cost between 250 and 500 phoenix. */
    public static final int JUMP_KEY_MIN_PRICE = 250;
    public static final int JUMP_KEY_MAX_PRICE = 500;

    /** Engineers may force one extra speed category, at the cost of light engine damage on failure. */
    public static int forcedEngineSpeed(int currentSpeedPercent, boolean success) {
        return forceEngines(currentSpeedPercent, success).speedPercent();
    }

    public record ForcedEngines(int speedPercent, boolean lightEngineDamage, boolean replotRoute) { }

    /** A failed attempt inflicts light engine damage and invalidates the plotted route. */
    public static ForcedEngines forceEngines(int currentSpeedPercent, boolean success) {
        int speed = adjustedSublightSpeed(currentSpeedPercent,
                success ? NavigationResult.CRITICAL_SUCCESS : NavigationResult.SUCCESS);
        return new ForcedEngines(speed, !success, !success);
    }

    private static void requireNonNegative(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Value must be finite and non-negative");
        }
    }
}
