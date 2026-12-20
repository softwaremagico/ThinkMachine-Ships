package com.softwaremagico.tm.ships;

import java.util.List;
import java.util.Objects;

/** Shipyard capacity is shared by hulls under simultaneous construction. */
public record ShipyardSchedule(Shipyard shipyard, List<ShipDesign> designs) {
    public ShipyardSchedule {
        Objects.requireNonNull(shipyard);
        designs = List.copyOf(designs);
        long used = designs.stream().mapToLong(d -> d.hull().size().damageModifier()).sum();
        if (used > shipyard.maxDamageModifier()
                || designs.stream().anyMatch(d -> !shipyard.canBuild(d.hull()) || !d.canInstallAt(shipyard))) {
            throw new IllegalArgumentException("Designs exceed shipyard capabilities");
        }
    }

    public int capacityUsed() {
        return designs.stream().mapToInt(d -> d.hull().size().damageModifier()).sum();
    }

    /** Reduction applies only when at most half the total yard is occupied. */
    public double constructionDays(ShipDesign design) {
        if (!designs.contains(Objects.requireNonNull(design))) {
            throw new IllegalArgumentException("Design is not in this schedule");
        }
        double base = 14.0 * design.hull().size().damageModifier() + design.constructionTimeHp();
        return capacityUsed() * 2L <= shipyard.maxDamageModifier() ? base * 0.75 : base;
    }
}
