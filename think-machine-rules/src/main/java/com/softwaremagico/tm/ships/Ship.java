package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Immutable base hull; equipment and operating costs are not included. */
public record Ship(ShipSize size, int technologyLevel, boolean military, boolean station) {
    private static final double[] PRICE_MULTIPLIERS = {0.5, 1, 1.5, 2, 3};

    public Ship {
        Objects.requireNonNull(size, "size");
        size.hpAt(technologyLevel);
    }

    public int crew() {
        return size.crew;
    }

    public double passengers() {
        return size.passengers * (military ? 0.5 : 1) * (station ? 2 : 1);
    }

    public double cargo() {
        return size.cargo * (military ? 0.25 : 1) * (station ? 2 : 1);
    }

    public double vitality() {
        return size.vitality * (military ? 1.3 : 1);
    }

    public double hp() {
        return size.hpAt(technologyLevel) * (station ? 1.5 : 1);
    }

    public int armor() {
        return military ? 2 : 1;
    }

    public double basePrice() {
        return size.price * (PRICE_MULTIPLIERS[technologyLevel - 4] + (military ? 0.5 : 0));
    }

    public int maneuver() {
        if (station) {
            throw new IllegalStateException("Stations cannot maneuver");
        }
        return size.maneuver;
    }

    public int speedPercent() {
        return station ? 0 : size.speedPercent;
    }

    public int hitModifier() {
        return size.hitModifier + (station ? 1 : 0);
    }

    public int airlocks() {
        return size.damageModifier;
    }

    public int jumpFuelCost() {
        return 100 * size.damageModifier;
    }
}
