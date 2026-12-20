package com.softwaremagico.tm.ships;

/** Ship weapons from the armament table. Damage is expressed in dice. */
public enum Weapon {
    LIGHT_BALLISTIC(4, 1, 1000, 2, 0, 500, true),
    MEDIUM_BALLISTIC(4, 1, 1500, 3, 0, 400, true),
    HEAVY_BALLISTIC(4, 1, 2000, 4, 0, 300, true),
    ANTI_ARMOR_BLASTER(6, 3, 5000, 6, 1, 0, true),
    ANTI_PERSONNEL_BLASTER(5, 0.5, 1000, 9, 0, 0, false),
    LIGHT_BLASTER(6, 1, 3000, 5, 1, 0, true),
    MEDIUM_BLASTER(6, 2, 5000, 6, 1, 0, true),
    HEAVY_BLASTER(6, 3, 7500, 7, 0, 0, true),
    REPEATING_BLASTER(6, 3, 6000, 5, 0, 0, true),
    LIGHT_MESON(7, 10, 20000, 12, -1, 0, false),
    MEDIUM_MESON(7, 15, 30000, 15, -2, 0, false),
    HEAVY_MESON(7, 20, 50000, 20, -2, 0, false),
    LIGHT_PLASMA(8, 4, 50000, 14, 1, 0, false),
    MEDIUM_PLASMA(8, 8, 100000, 18, 1, 0, false),
    HEAVY_PLASMA(8, 12, 150000, 24, 1, 0, false),
    LIGHT_PROJECTILE(4, 2, 1000, 6, -1, 12, true),
    MEDIUM_PROJECTILE(4, 4, 2000, 8, -2, 8, true),
    HEAVY_PROJECTILE(5, 6, 4000, 10, -3, 4, true),
    ROCKET_LAUNCHER(4, 2, 2000, 5, 0, 24, true),
    TORPEDO_LAUNCHER(5, 3, 6000, 15, -2, 2, false),
    EMP_TORPEDO_LAUNCHER(7, 3, 8000, 6, -2, 2, false),
    LIGHT_LASER(5, 1, 1000, 3, 1, 0, true),
    MEDIUM_LASER(5, 1, 2000, 4, 1, 0, true),
    HEAVY_LASER(5, 2, 3000, 5, 1, 0, true),
    DEFENSIVE_BEAM(7, 4, 8000, 8, 2, 0, true),
    LARGE_DEFENSIVE_BEAM(7, 6, 10000, 10, 2, 0, true),
    SINGLE_MISSILE_SYSTEM(4, 0.5, 500, 0, 0, 1, true),
    MULTIPLE_MISSILE_SYSTEM(4, 3, 4000, 0, 0, 12, true),
    ROTARY_MISSILE_SYSTEM(4, 2, 2000, 0, 0, 6, true);

    private final int tech, price, damage, difficulty, ammunition;
    private final double hp;
    private final boolean turretAllowed;

    Weapon(int tech, double hp, int price, int damage, int difficulty, int ammunition, boolean turretAllowed) {
        this.tech = tech;
        this.hp = hp;
        this.price = price;
        this.damage = damage;
        this.difficulty = difficulty;
        this.ammunition = ammunition;
        this.turretAllowed = turretAllowed;
    }

    public Equipment equipment(boolean turret, boolean extraAmmunition) {
        if (turret && !turretAllowed) {
            throw new IllegalArgumentException("Turret not available for this weapon");
        }
        if (extraAmmunition && ammunition == 0) {
            throw new IllegalArgumentException("Weapon has no ammunition capacity");
        }
        double extraHp = turret ? Math.max(0.5, hp / 3) : 0;
        return new Equipment(name(), Shipyard.Category.WEAPONS, tech,
                hp + extraHp + (extraAmmunition ? 1 : 0),
                price * (turret ? 1.2 : 1) + (extraAmmunition ? 800 : 0), true, true, false);
    }

    public int damageDice() { return damage; }
    public int difficultyModifier() { return difficulty; }
    public int ammunition() { return ammunition; }

    /** The manual does not specify rounding when the 50% increase is fractional. */
    public double ammunitionCapacity(boolean extraAmmunition) {
        if (extraAmmunition && ammunition == 0) {
            throw new IllegalArgumentException("Weapon has no ammunition capacity");
        }
        return ammunition * (extraAmmunition ? 1.5 : 1);
    }

    /** An empty result means the armament table gives no unit price. */
    public java.util.OptionalInt ammunitionUnitPrice() {
        return switch (this) {
            case LIGHT_BALLISTIC, MEDIUM_BALLISTIC, HEAVY_BALLISTIC -> java.util.OptionalInt.of(5);
            case ROCKET_LAUNCHER -> java.util.OptionalInt.of(50);
            case TORPEDO_LAUNCHER -> java.util.OptionalInt.of(500);
            case EMP_TORPEDO_LAUNCHER -> java.util.OptionalInt.of(2000);
            default -> java.util.OptionalInt.empty();
        };
    }
}
