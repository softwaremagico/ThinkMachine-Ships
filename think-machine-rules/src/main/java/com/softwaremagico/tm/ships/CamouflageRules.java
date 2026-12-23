package com.softwaremagico.tm.ships;

/** Tactical restrictions imposed by cloaking fields (manual pp. 19-20). */
public final class CamouflageRules {
    public enum WeaponOutcome { EFFECTIVE, INEFFECTIVE, DETONATES_ON_LAUNCH }

    private static final int MAX_LEVEL = 3;

    private CamouflageRules() { }

    public static boolean missileDetonatesImmediately() {
        return true;
    }

    /** No energy weapon is effective inside a cloaking field. */
    public static boolean weaponEffective(boolean kinetic) {
        return kinetic;
    }

    /** Firing from within an active field; the outcome depends on the armament rather than the field type. */
    public static WeaponOutcome weaponOutcome(Weapon weapon) {
        return switch (java.util.Objects.requireNonNull(weapon)) {
            case LIGHT_BALLISTIC, MEDIUM_BALLISTIC, HEAVY_BALLISTIC,
                    LIGHT_PROJECTILE, MEDIUM_PROJECTILE, HEAVY_PROJECTILE -> WeaponOutcome.EFFECTIVE;
            case TORPEDO_LAUNCHER, EMP_TORPEDO_LAUNCHER -> WeaponOutcome.DETONATES_ON_LAUNCH;
            case SINGLE_MISSILE_SYSTEM, MULTIPLE_MISSILE_SYSTEM, ROTARY_MISSILE_SYSTEM ->
                    throw new IllegalArgumentException("Use the round loaded in this launcher");
            default -> WeaponOutcome.INEFFECTIVE;
        };
    }

    public static WeaponOutcome weaponOutcome(Missile round) {
        return java.util.Objects.requireNonNull(round).bomb() ? WeaponOutcome.INEFFECTIVE
                : WeaponOutcome.DETONATES_ON_LAUNCH;
    }

    /** Spectrum distorters give -2 to hit per field level. */
    public static int visualToHitPenalty(boolean spectrumDistortion, int level) {
        requireLevel(level);
        return spectrumDistortion ? -2 * level : 0;
    }

    /** Only temporal distortion imposes a -1 piloting and firing penalty on its crew. */
    public static int maneuverPenalty(CloakingField field) {
        return java.util.Objects.requireNonNull(field) == CloakingField.TEMPORAL ? -1 : 0;
    }

    /** Shots against an active temporal field hit only on an additional d20 result of 13 or less. */
    public static boolean temporalFieldAllowsHit(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= 13;
    }

    public static boolean canCombine(boolean spectrumDistortion, boolean gravitationalDistortion) {
        return !(spectrumDistortion && gravitationalDistortion);
    }

    private static void requireLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Cloaking field level must be 1-3");
        }
    }
}
