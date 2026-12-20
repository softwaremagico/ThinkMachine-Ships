package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Rate of fire and governing attribute from the armament table. */
public final class WeaponOperation {
    public enum Attribute { DEXTERITY, INTELLIGENCE, NOT_APPLICABLE }
    public record Rate(int shots, int turns, boolean automatic) { }
    private WeaponOperation() { }

    public static Attribute attribute(Weapon weapon) {
        return switch (Objects.requireNonNull(weapon)) {
            case LIGHT_MESON, MEDIUM_MESON, HEAVY_MESON, HEAVY_PLASMA,
                    TORPEDO_LAUNCHER, EMP_TORPEDO_LAUNCHER, DEFENSIVE_BEAM, LARGE_DEFENSIVE_BEAM ->
                    Attribute.INTELLIGENCE;
            case SINGLE_MISSILE_SYSTEM, MULTIPLE_MISSILE_SYSTEM, ROTARY_MISSILE_SYSTEM -> Attribute.NOT_APPLICABLE;
            default -> Attribute.DEXTERITY;
        };
    }

    public static Rate rate(Weapon weapon) {
        return switch (Objects.requireNonNull(weapon)) {
            case LIGHT_BALLISTIC, MEDIUM_BALLISTIC, HEAVY_BALLISTIC, REPEATING_BLASTER,
                    ROCKET_LAUNCHER, MULTIPLE_MISSILE_SYSTEM -> new Rate(3, 1, true);
            case ANTI_PERSONNEL_BLASTER, LIGHT_PROJECTILE, LIGHT_LASER, MEDIUM_LASER, HEAVY_LASER ->
                    new Rate(2, 1, false);
            case MEDIUM_MESON, MEDIUM_PLASMA, HEAVY_PROJECTILE, LARGE_DEFENSIVE_BEAM -> new Rate(1, 2, false);
            case HEAVY_MESON, HEAVY_PLASMA -> new Rate(1, 3, false);
            default -> new Rate(1, 1, false);
        };
    }

    public static int minimumCrew(Weapon weapon) {
        return switch (Objects.requireNonNull(weapon)) {
            case LIGHT_MESON -> 4;
            case MEDIUM_MESON -> 8;
            case HEAVY_MESON -> 16;
            case HEAVY_PLASMA -> 5;
            default -> 1;
        };
    }
}
