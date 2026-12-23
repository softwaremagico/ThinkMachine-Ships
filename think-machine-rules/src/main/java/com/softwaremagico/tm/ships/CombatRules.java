package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Deterministic parts of damage and repair; callers resolve dice and skill rolls. */
public final class CombatRules {
    public enum Location {
        HULL, ENGINES, SENSORS, LIFE_SUPPORT, WEAPONS, CARGO, MANEUVER_THRUSTERS,
        JUMP_DRIVE, SHIELD_GENERATOR, COMPUTERS, BRIDGE
    }
    public enum Damage { INTACT, LIGHT, MEDIUM, SERIOUS, DESTROYED }
    public enum Repair { LIGHT, MEDIUM, SERIOUS, NEW }

    private static final int[][] REPAIR_SUCCESSES = {
        {5, 10, 25, 30}, {10, 25, 50, 60}, {25, 50, 100, 150},
        {50, 100, 200, 300}, {100, 200, 400, 600}, {200, 400, 800, 1200}
    };

    private CombatRules() { }

    public static Location hitLocation(int d20, boolean shuttleInLargeBattle, boolean hasComputers) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        if (shuttleInLargeBattle || d20 <= 10) {
            return Location.HULL;
        }
        return switch (d20) {
            case 11 -> Location.ENGINES;
            case 12 -> Location.SENSORS;
            case 13 -> Location.LIFE_SUPPORT;
            case 14 -> Location.WEAPONS;
            case 15 -> Location.CARGO;
            case 16 -> Location.MANEUVER_THRUSTERS;
            case 17 -> Location.JUMP_DRIVE;
            case 18 -> Location.SHIELD_GENERATOR;
            case 19 -> hasComputers ? Location.COMPUTERS : Location.HULL;
            default -> Location.BRIDGE;
        };
    }

    public static Damage systemDamage(double accumulatedDamage, double systemDamageModifier) {
        if (!Double.isFinite(accumulatedDamage) || accumulatedDamage < 0
                || !Double.isFinite(systemDamageModifier) || systemDamageModifier <= 0) {
            throw new IllegalArgumentException("Invalid damage or system damage modifier");
        }
        return Damage.values()[(int) Math.min(4, Math.floor(accumulatedDamage / systemDamageModifier))];
    }

    public static int repairSuccesses(ShipSize size, Repair repair) {
        return REPAIR_SUCCESSES[Objects.requireNonNull(size).ordinal()][Objects.requireNonNull(repair).ordinal()];
    }

    public static int repairPatches(Damage damage, int damageModifier) {
        if (damageModifier <= 0) {
            throw new IllegalArgumentException("Damage modifier must be positive");
        }
        return switch (Objects.requireNonNull(damage)) {
            case LIGHT -> 0;
            case MEDIUM -> damageModifier;
            case SERIOUS -> 2 * damageModifier;
            default -> throw new IllegalArgumentException("System is intact or must be replaced");
        };
    }

    public static int maximumRepairWorkers(Ship ship, boolean hull) {
        return Objects.requireNonNull(ship).size().damageModifier() * (hull ? 2 : 1);
    }

    /** Each worker rolls once per hour, except when the crew resolves the work with a shared roll. */
    public static int repairRollsPerHour(Ship ship, boolean hull, int assignedWorkers, boolean sharedRoll) {
        int maximumWorkers = maximumRepairWorkers(ship, hull);
        if (assignedWorkers < 0 || assignedWorkers > maximumWorkers) {
            throw new IllegalArgumentException("Invalid number of repair workers");
        }
        return sharedRoll ? Math.min(1, assignedWorkers) : assignedWorkers;
    }

    public static int hullRepairSuccesses(ShipSize size, boolean criticalVitality) {
        return repairSuccesses(size, criticalVitality ? Repair.MEDIUM : Repair.LIGHT);
    }

    /** Anti-friction coating adds a variable armor bonus (roll the indicated dice). */
    public static int antiFrictionArmorDice(boolean physical) {
        return physical ? AntiFrictionGel.PHYSICAL.defenseDice() : AntiFrictionGel.ENERGY.defenseDice();
    }

    /** Evasive success subtracts one from every attack against the ship. */
    public static int evasionPenalty(int victoryPoints) {
        if (victoryPoints < 0) {
            throw new IllegalArgumentException("Victory points cannot be negative");
        }
        return -victoryPoints;
    }

    /** Engineers add their victory points to the pilot's in a pursuit. */
    public static int pursuitVictoryPoints(int pilotVictoryPoints, int engineerVictoryPoints) {
        if (pilotVictoryPoints < 0 || engineerVictoryPoints < 0) {
            throw new IllegalArgumentException("Victory points cannot be negative");
        }
        return pilotVictoryPoints + engineerVictoryPoints;
    }

    /** A fumble while forcing engines leaves the ship adrift for at least one hour. */
    public static boolean enginesDisabledByFumble(boolean fumble) {
        return fumble;
    }

    public static boolean dodgeSucceeds(int pilotVictoryPoints, int attackerVictoryPoints) {
        if (pilotVictoryPoints < 0 || attackerVictoryPoints < 0) {
            throw new IllegalArgumentException("Victory points cannot be negative");
        }
        return pilotVictoryPoints > attackerVictoryPoints;
    }

    /** The winner of a pursuit may close or open one distance point per turn. */
    public static int pursuitDistanceChange(int victoryPoints, boolean close) {
        if (victoryPoints < 0) {
            throw new IllegalArgumentException("Victory points cannot be negative");
        }
        return victoryPoints == 0 ? 0 : (close ? -1 : 1);
    }

    /** Stations and disabled ships lose a pursuit contest against a ship that can move. */
    public static boolean winsPursuit(Ship ship, boolean disabled, int victoryPoints,
                                      Ship opponent, boolean opponentDisabled, int opponentVictoryPoints) {
        Objects.requireNonNull(ship);
        Objects.requireNonNull(opponent);
        if (victoryPoints < 0 || opponentVictoryPoints < 0) {
            throw new IllegalArgumentException("Victory points cannot be negative");
        }
        return !ship.station() && !disabled
                && (opponent.station() || opponentDisabled || victoryPoints > opponentVictoryPoints);
    }

    public record RamDamage(double attacker, double target, boolean attackerDestroyed) { }

    /** Damage dice before armor and other mitigation, using armor values supplied by the caller. */
    public static RamDamage ram(Ship attacker, Ship target, int victoryPoints, double attackerArmor,
                                double targetArmor, boolean ramProw, boolean kamikaze, double tractorAdjustment) {
        Objects.requireNonNull(attacker);
        Objects.requireNonNull(target);
        if (attacker.station() || attacker.size().ordinal() > target.size().ordinal() + 1
                || victoryPoints < 0 || !Double.isFinite(attackerArmor) || attackerArmor < 0
                || !Double.isFinite(targetArmor) || targetArmor < 0 || !Double.isFinite(tractorAdjustment)) {
            throw new IllegalArgumentException("Invalid ram");
        }
        double attackerDamage = target.size().damageModifier() * (ramProw ? 1 : 2)
                - victoryPoints + targetArmor + tractorAdjustment;
        double targetDamage = attacker.size().damageModifier() * (ramProw ? 4 : 3)
                + victoryPoints + attackerArmor + tractorAdjustment;
        double multiplier = kamikaze ? 2 : 1;
        return new RamDamage(Math.max(0, attackerDamage) * multiplier, Math.max(0, targetDamage) * multiplier, kamikaze);
    }
}
