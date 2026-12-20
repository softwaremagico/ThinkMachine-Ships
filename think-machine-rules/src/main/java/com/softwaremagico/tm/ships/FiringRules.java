package com.softwaremagico.tm.ships;

/** Weapon firing modes; ammunition availability is managed by the caller. */
public final class FiringRules {
    public enum Mode { SINGLE, BURST, SALVO, FULL }
    public record Attack(int ammunition, int hitModifier, int damageDiceBonus) { }
    public record Range(boolean allowed, int hitModifier) { }

    private FiringRules() { }

    public static Attack rockets(Mode mode, int remainingAmmunition) {
        if (remainingAmmunition < 0) {
            throw new IllegalArgumentException("Invalid ammunition");
        }
        Attack attack = switch (java.util.Objects.requireNonNull(mode)) {
            case SINGLE -> new Attack(1, 0, 0);
            case BURST -> new Attack(3, 0, 1);
            case SALVO -> new Attack(6, 0, 3);
            case FULL -> new Attack(remainingAmmunition, 0, 6);
        };
        if (attack.ammunition() == 0 || attack.ammunition() > remainingAmmunition) {
            throw new IllegalArgumentException("Insufficient ammunition");
        }
        return attack;
    }

    public static Attack missiles(Mode mode, int remainingAmmunition) {
        if (remainingAmmunition < 0) {
            throw new IllegalArgumentException("Invalid ammunition");
        }
        Attack attack = switch (java.util.Objects.requireNonNull(mode)) {
            case SINGLE -> new Attack(1, 0, 0);
            case BURST -> new Attack(3, 1, 1);
            case SALVO -> new Attack(6, 2, 3);
            case FULL -> throw new IllegalArgumentException("Missiles have no full-fire mode");
        };
        if (attack.ammunition() > remainingAmmunition) {
            throw new IllegalArgumentException("Insufficient ammunition");
        }
        return attack;
    }

    public static Range range(Weapon weapon, double distance) {
        java.util.Objects.requireNonNull(weapon);
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException("Invalid distance");
        }
        boolean longRange = switch (weapon) {
            case LIGHT_MESON, MEDIUM_MESON, HEAVY_MESON, HEAVY_PROJECTILE,
                    TORPEDO_LAUNCHER, EMP_TORPEDO_LAUNCHER -> true;
            default -> false;
        };
        if (distance <= 1) {
            return new Range(true, 0);
        }
        return distance <= 5 && longRange ? new Range(true, -4) : new Range(false, 0);
    }

    public static int aimedShotModifier(CombatRules.Location location) {
        return java.util.Objects.requireNonNull(location) == CombatRules.Location.HULL ? -2 : -6;
    }

    public static int antiArmorProtection(int armor) {
        if (armor < 0) {
            throw new IllegalArgumentException("Invalid armor");
        }
        return armor / 2 + armor % 2;
    }

    public static int defensiveBeamModifier(boolean workingSensors, boolean detected) {
        return workingSensors && detected ? 2 : -3;
    }

    public enum LaserEnvironment { CLEAR, DUST_CLOUD, NEBULA }
    public static int laserDamageModifier(LaserEnvironment environment) {
        return switch (java.util.Objects.requireNonNull(environment)) {
            case CLEAR -> 0;
            case DUST_CLOUD -> -1;
            case NEBULA -> -3;
        };
    }

    public enum RepeatingBlasterMode { SINGLE, BURST, LONG_BURST }
    public record BlasterAttack(int hitModifier, int damageDiceBonus, boolean reloadCanStartImmediately) { }

    public static BlasterAttack repeatingBlaster(RepeatingBlasterMode mode) {
        return switch (java.util.Objects.requireNonNull(mode)) {
            case SINGLE -> new BlasterAttack(0, 0, true);
            case BURST -> new BlasterAttack(-1, 1, true);
            case LONG_BURST -> new BlasterAttack(-2, 3, false);
        };
    }

    public static boolean rechargeCapacitor(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 <= 14;
    }

    public static int electromagneticTorpedoSystemHits(boolean penetratedShields, boolean heavy) {
        return !penetratedShields ? 0 : heavy ? 8 : 5;
    }

    public static int ballisticBurstAmmunition() { return 100; }
}
