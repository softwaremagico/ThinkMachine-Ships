package com.softwaremagico.tm.ships;

import java.util.Objects;

/** A single installed system. Values are the normal, non-miniaturized values. */
public record Equipment(String name, Shipyard.Category category, int technologyLevel, double hp,
                        double price, boolean weapon, boolean supertechnologyAllowed,
                        boolean supertechnology) {
    public Equipment {
        Objects.requireNonNull(name);
        Objects.requireNonNull(category);
        if (name.isBlank() || technologyLevel < 4 || technologyLevel > 8
                || !Double.isFinite(hp) || hp < 0 || !Double.isFinite(price) || price < 0
                || supertechnology && !supertechnologyAllowed) {
            throw new IllegalArgumentException("Invalid equipment");
        }
    }

    public double installedHp() {
        return supertechnology ? hp / 2 : hp;
    }

    public double installedPrice() {
        return supertechnology ? price * 5 : price;
    }

    public int effectiveTechnologyLevel() {
        return technologyLevel + (supertechnology ? 1 : 0);
    }

    public double constructionTimeHp() {
        return supertechnology ? hp * 2 : hp;
    }

    public Equipment miniaturized() {
        return new Equipment(name, category, technologyLevel, hp, price, weapon, supertechnologyAllowed, true);
    }
}
