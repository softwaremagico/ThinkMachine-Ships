package com.softwaremagico.tm.ships;

/** Tactical restrictions imposed by cloaking fields (manual pp. 19-20). */
public final class CamouflageRules {
    private static final int MAX_LEVEL = 3;

    private CamouflageRules() { }

    public static boolean missileDetonatesImmediately() {
        return true;
    }

    /** No energy weapon is effective inside a cloaking field. */
    public static boolean weaponEffective(boolean kinetic) {
        return kinetic;
    }

    /** Spectrum distorters give -2 to hit per field level; all fields give -1 to pilot/fire manoeuvres. */
    public static int visualToHitPenalty(boolean spectrumDistortion, int level) {
        requireLevel(level);
        return spectrumDistortion ? -2 * level : 0;
    }

    public static int maneuverPenalty() {
        return -1;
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
