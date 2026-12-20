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

    private static void requireLevel(int level) {
        if (level < 1 || level > 20) {
            throw new IllegalArgumentException("Beam level must be 1–20");
        }
    }
}
