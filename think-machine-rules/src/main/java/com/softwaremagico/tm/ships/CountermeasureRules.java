package com.softwaremagico.tm.ships;

/** Observable effects of ECM and decoys. */
public final class CountermeasureRules {
    public record DecoyRelease(int remainingUses, int turn, int hitModifier) {
        public int modifierAgainst(int attackTurn, boolean missileOrTorpedo) {
            return missileOrTorpedo && attackTurn == turn ? hitModifier : 0;
        }
    }

    private CountermeasureRules() { }

    public static int ecmSensorModifier(int level) {
        return -checkedEcmLevel(level);
    }

    public static int ecmMissileHitModifier(int level) {
        return -checkedEcmLevel(level);
    }

    public static int ecmCommunicationRangeAu(int level) {
        return checkedEcmLevel(level);
    }

    public static int decoyUses(int extraCapacityIncrements) {
        if (extraCapacityIncrements < 0) {
            throw new IllegalArgumentException("Invalid decoy capacity");
        }
        return Math.addExact(10, Math.multiplyExact(5, extraCapacityIncrements));
    }

    public static int decoyMissileHitModifier(int pilotSuccesses) {
        if (pilotSuccesses < 0) {
            throw new IllegalArgumentException("Successes cannot be negative");
        }
        return -pilotSuccesses;
    }

    /** One release consumes one use, even on a failed pilot roll. */
    public static DecoyRelease releaseDecoy(int availableUses, int turn, int pilotSuccesses) {
        if (availableUses < 1 || turn < 1) {
            throw new IllegalArgumentException("Invalid decoy inventory or combat turn");
        }
        return new DecoyRelease(availableUses - 1, turn, decoyMissileHitModifier(pilotSuccesses));
    }

    private static int checkedEcmLevel(int level) {
        if (level < 1 || level > 8) {
            throw new IllegalArgumentException("ECM level must be 1–8");
        }
        return level;
    }
}
