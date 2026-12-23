package com.softwaremagico.tm.ships;

import java.util.Map;
import java.util.Objects;

/** Shipyard capabilities by equipment category. */
public record Shipyard(boolean military, int maxDamageModifier, Map<Category, Integer> technology) {
    public enum Category {
        AUTOMATION, SENSORS, CONSTRUCTION, LIFE_SUPPORT, PROPULSION, WEAPONS, SHIELDS, STEALTH
    }

    public Shipyard {
        if (maxDamageModifier < 1) {
            throw new IllegalArgumentException("Shipyard capacity must be positive");
        }
        technology = Map.copyOf(Objects.requireNonNull(technology, "technology"));
        if (technology.values().stream().anyMatch(level -> level < 0 || level > 8)) {
            throw new IllegalArgumentException("Technology levels must be between 0 and 8");
        }
    }

    public int level(Category category) {
        return technology.getOrDefault(Objects.requireNonNull(category), 0);
    }

    public boolean canBuild(Ship ship) {
        Objects.requireNonNull(ship);
        return (!ship.military() || military)
                && ship.size().damageModifier() <= maxDamageModifier
                && level(Category.CONSTRUCTION) >= ship.technologyLevel()
                && level(Category.SENSORS) >= 4
                && level(Category.LIFE_SUPPORT) >= 4
                && level(Category.PROPULSION) >= 4;
    }

    public boolean canInstall(Category category, int equipmentTechnology) {
        return equipmentTechnology >= 4 && equipmentTechnology <= level(category);
    }

    /** Atmospheric aerodynamics must be fitted during original construction. */
    public boolean canRetrofit(Equipment equipment) {
        Objects.requireNonNull(equipment);
        return !(equipment.category() == Category.CONSTRUCTION && equipment.name().equals("Aerodynamic hull"))
                && canInstall(equipment.category(), equipment.effectiveTechnologyLevel());
    }

    public boolean canRepair(Category category, int equipmentTechnology) {
        return equipmentTechnology >= 4 && equipmentTechnology <= level(category) + 1;
    }

    /** Used HP must include supertechnology at twice its normal HP for time calculation. */
    public double constructionDays(Ship ship, double timeAdjustedHp) {
        if (!canBuild(ship) || !Double.isFinite(timeAdjustedHp) || timeAdjustedHp < 0) {
            throw new IllegalArgumentException("Invalid ship or HP for this shipyard");
        }
        double days = ship.size().damageModifier() * 14 + timeAdjustedHp;
        return ship.size().damageModifier() * 2 <= maxDamageModifier ? days * 0.75 : days;
    }
}
