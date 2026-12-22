package com.softwaremagico.tm.ships;

/** Tractor beam targeting and towing calculations. */
public final class TractorRules {
    private TractorRules() { }

    public static boolean canTarget(int beamLevel, Ship target) {
        requireLevel(beamLevel);
        return java.util.Objects.requireNonNull(target).size().damageModifier() <= beamLevel;
    }

    public static int maneuverPenalty(int beamLevel, Ship target) {
        if (!canTarget(beamLevel, target)) {
            throw new IllegalArgumentException("Target is too large for the beam");
        }
        return -(beamLevel - target.size().damageModifier());
    }

    /** A target whose engines still work may resist being towed. */
    public static boolean canTow(Ship target, int totalBeamLevels, boolean targetResistsWithEngines) {
        java.util.Objects.requireNonNull(target);
        if (totalBeamLevels < 0) {
            throw new IllegalArgumentException("Invalid total beam levels");
        }
        return !targetResistsWithEngines
                && totalBeamLevels > 2 * target.size().damageModifier();
    }

    public static boolean immobilized(int resultingManeuver) {
        return resultingManeuver < -10;
    }

    public static double collisionDiceAdjustment(int beamLevel) {
        requireLevel(beamLevel);
        return beamLevel / 2.0;
    }

    /** A ship may aim only one tractor beam at the same target. */
    public static boolean canAim(int beamsAlreadyAimedAtTarget) {
        if (beamsAlreadyAimedAtTarget < 0) {
            throw new IllegalArgumentException("Invalid beam count");
        }
        return beamsAlreadyAimedAtTarget == 0;
    }

    /** A tractor beam can push a ship into a landing bay if the bay can hold it. */
    public static boolean canPushIntoBay(int beamLevel, Ship target, Bay.Size baySize, boolean landingGear) {
        java.util.Objects.requireNonNull(baySize);
        if (java.util.Objects.requireNonNull(target).size().ordinal() > ShipSize.HEAVY_FREIGHTER.ordinal()) {
            return false;
        }
        return canTarget(beamLevel, target)
                && Bay.landingCapacity(baySize, targetBaySize(target), landingGear) > 0;
    }

    /** Towing reduces the towing ship's sublight speed by half. */
    public static double towedSpeedPercent(int towingSpeedPercent) {
        if (towingSpeedPercent < 0) {
            throw new IllegalArgumentException("Invalid speed");
        }
        return towingSpeedPercent / 2.0;
    }

    private static Bay.Size targetBaySize(Ship target) {
        return switch (target.size()) {
            case SHUTTLE -> Bay.Size.SHUTTLE;
            case FREIGHTER -> Bay.Size.FREIGHTER;
            case TRANSPORT -> Bay.Size.TRANSPORT;
            case HEAVY_FREIGHTER -> Bay.Size.HEAVY_FREIGHTER;
            default -> throw new IllegalArgumentException("Target is too large for any published bay");
        };
    }

    private static void requireLevel(int level) {
        if (level < 1 || level > 20) {
            throw new IllegalArgumentException("Beam level must be 1–20");
        }
    }
}
