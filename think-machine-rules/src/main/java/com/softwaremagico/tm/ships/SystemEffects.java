package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Damage effects in the system damage table. Destroyed systems are inoperable. */
public final class SystemEffects {
    public enum System { ENGINES, SENSORS, LIFE_SUPPORT, CARGO, COMPUTERS, MANEUVER_THRUSTERS, JUMP_DRIVE,
        SHIELD_GENERATOR, BRIDGE, WEAPON }

    public record Effect(double capacityMultiplier, int skillModifier, boolean impulseOnly,
                         boolean inoperable, boolean lifeSupportExpiresAfter24Hours) { }

    private SystemEffects() { }

    public static Effect effect(System system, CombatRules.Damage damage) {
        Objects.requireNonNull(system);
        Objects.requireNonNull(damage);
        if (damage == CombatRules.Damage.DESTROYED) {
            return new Effect(0, 0, false, true, system == System.LIFE_SUPPORT);
        }
        if (damage == CombatRules.Damage.INTACT) {
            return new Effect(1, 0, false, false, false);
        }
        int level = damage.ordinal();
        return switch (system) {
            case ENGINES -> switch (damage) {
                case LIGHT -> new Effect(0.5, 0, false, false, false);
                case MEDIUM -> new Effect(0, 0, true, false, false);
                default -> new Effect(0, 0, false, true, false);
            };
            case SENSORS, LIFE_SUPPORT, JUMP_DRIVE -> new Effect(
                    level == 1 ? 0.5 : level == 2 ? 0.25 : 0, 0, false, level == 3,
                    system == System.LIFE_SUPPORT && level == 3);
            case CARGO -> new Effect(1, 0, false, false, false);
            case COMPUTERS -> throw new UnsupportedOperationException(
                    "The manual does not specify computer effects by damage grade");
            case MANEUVER_THRUSTERS -> new Effect(1, -2 * level, false, false, false);
            case BRIDGE -> new Effect(1, -2 * level, false, false, false);
            case WEAPON -> new Effect(level == 3 ? 0 : 1, level == 1 ? -4 : level == 2 ? -6 : 0,
                    false, level == 3, false);
            case SHIELD_GENERATOR -> new Effect(level == 1 ? 0.5 : level == 2 ? 0.25 : 0,
                    0, false, level == 3, false);
        };
    }

    /** Medium shield-generator damage also halves shield vitality. */
    public static double shieldVitalityMultiplier(CombatRules.Damage damage) {
        return switch (Objects.requireNonNull(damage)) {
            case INTACT, LIGHT -> 1;
            case MEDIUM -> 0.5;
            case SERIOUS, DESTROYED -> 0;
        };
    }
}
