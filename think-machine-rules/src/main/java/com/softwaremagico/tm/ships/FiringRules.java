package com.softwaremagico.tm.ships;

/** Weapon firing modes; ammunition availability is managed by the caller. */
public final class FiringRules {
    public enum Mode { SINGLE, BURST, SALVO, FULL }
    public record Attack(int ammunition, int hitModifier, int damageDiceBonus) { }
    public record Range(boolean allowed, int hitModifier) { }
    public enum SurfaceAttack { ALLOWED, HEAT_RESISTANT_AMMUNITION_REQUIRED, DISALLOWED, CONTRADICTORY, NOT_SPECIFIED }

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

    /** A shield gets +2 resistance against an anti-armor blaster hit. */
    public static int antiArmorBlasterShieldBonus() {
        return 2;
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

    /** Tracks the capacitor after a burst; weapon cadence is resolved separately. */
    public record BlasterRecharge(int firedOn, boolean longBurst, int lastAttempt, boolean charged) {
        public BlasterRecharge {
            if (firedOn < 1 || lastAttempt < 0 || (lastAttempt != 0 && lastAttempt < firedOn)
                    || (charged && lastAttempt == 0)) {
                throw new IllegalArgumentException("Invalid blaster recharge state");
            }
        }

        public boolean canAttempt(int turn) {
            return !charged && turn >= firedOn && (!longBurst || turn > firedOn) && turn > lastAttempt;
        }

        public BlasterRecharge attempt(int turn, int d20) {
            if (!canAttempt(turn)) {
                throw new IllegalStateException("Cannot recharge this turn");
            }
            return new BlasterRecharge(firedOn, longBurst, turn, rechargeCapacitor(d20));
        }

        public boolean canFire(int turn) {
            return charged && (longBurst ? turn > lastAttempt : turn >= lastAttempt);
        }
    }

    public static BlasterRecharge blasterRechargeAfterBurst(RepeatingBlasterMode mode, int turn) {
        if (java.util.Objects.requireNonNull(mode) == RepeatingBlasterMode.SINGLE) {
            throw new IllegalArgumentException("Single shots do not need a capacitor recharge roll");
        }
        return new BlasterRecharge(turn, mode == RepeatingBlasterMode.LONG_BURST, 0, false);
    }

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

    /** Rolls referring to the hull or crew have no effect; repeated system locations count separately. */
    public static java.util.List<CombatRules.Location> electromagneticTorpedoLocations(
            boolean penetratedShields, boolean heavy, boolean hasComputers, int... rolls) {
        int expected = electromagneticTorpedoSystemHits(penetratedShields, heavy);
        if (rolls.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " location rolls");
        }
        java.util.List<CombatRules.Location> locations = new java.util.ArrayList<>();
        for (int roll : rolls) {
            CombatRules.Location location = CombatRules.hitLocation(roll, false, hasComputers);
            if (location != CombatRules.Location.HULL && location != CombatRules.Location.BRIDGE) {
                locations.add(location);
            }
        }
        return java.util.List.copyOf(locations);
    }

    public static int electromagneticTorpedoPrice(boolean heavy) {
        return heavy ? 3000 : Weapon.EMP_TORPEDO_LAUNCHER.ammunitionUnitPrice().orElseThrow();
    }

    public static int ballisticBurstAmmunition() { return 100; }

    /** Anti-armor ballistic ammunition costs twice as much per bullet. */
    public static double ballisticAntiArmorBulletPrice(double normalPrice) {
        if (normalPrice < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        return normalPrice * 2;
    }

    /** Anti-personnel blasters do not deal x3 damage to characters, but /3 against ships. */
    public static int antiPersonnelDamage(int baseDamage, boolean againstShip) {
        if (baseDamage < 0) {
            throw new IllegalArgumentException("Invalid damage");
        }
        return againstShip ? (int) Math.ceil(baseDamage / 3.0) : baseDamage;
    }

    /** Surface bombardment with meson cannons uses the slower cadence stated in the text. */
    public static int mesonSurfaceFireInterval(Weapon weapon) {
        return switch (java.util.Objects.requireNonNull(weapon)) {
            case LIGHT_MESON -> 1;
            case MEDIUM_MESON -> 4;
            case HEAVY_MESON -> 6;
            default -> throw new IllegalArgumentException("Weapon is not a meson cannon");
        };
    }

    /** Published cases for attacking a planet's surface from orbit. */
    public static SurfaceAttack surfaceAttack(Weapon weapon) {
        return switch (java.util.Objects.requireNonNull(weapon)) {
            case LIGHT_MESON, MEDIUM_MESON, HEAVY_PLASMA -> SurfaceAttack.ALLOWED;
            case LIGHT_PLASMA, MEDIUM_PLASMA -> SurfaceAttack.DISALLOWED;
            case HEAVY_PROJECTILE -> SurfaceAttack.HEAT_RESISTANT_AMMUNITION_REQUIRED;
            // The text mentions light and medium guns, then gives a cadence for the heavy gun.
            case HEAVY_MESON -> SurfaceAttack.CONTRADICTORY;
            default -> SurfaceAttack.NOT_SPECIFIED;
        };
    }

    /** Sensor-guided missiles cost double and gain +1 when a weapon lock is achieved. */
    public static double guidedMissilePrice(double normalPrice) {
        if (normalPrice < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        return normalPrice * 2;
    }

    public static int guidedMissileHitBonus(boolean locked) {
        return locked ? 1 : 0;
    }

    /** Ballistic sweeps multiply ranges by twenty. */
    public static double ballisticSweepRange(double normalRange) {
        if (normalRange < 0) {
            throw new IllegalArgumentException("Invalid range");
        }
        return normalRange * 20;
    }
}
