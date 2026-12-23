package com.softwaremagico.tm.ships;

/** Atmospheric and aquatic operation modifiers. */
public final class EnvironmentRules {
    private EnvironmentRules() { }

    /** Gel mitigates strong air currents, not the separate penalty for lacking aerodynamics. */
    public static int atmosphericPilotingPenalty(boolean aerodynamicHull, boolean antiFrictionGel) {
        if (aerodynamicHull) {
            return 0;
        }
        return -6;
    }

    /** An aquatic hull allows surface operation up to destroyer size. */
    public static boolean canOperateOnWater(Ship ship, boolean aquaticHull) {
        return aquaticHull
                && java.util.Objects.requireNonNull(ship).size().ordinal() <= ShipSize.HEAVY_FREIGHTER.ordinal();
    }

    /** Water landing and takeoff do not require the separate watercraft skill. */
    public static boolean canNavigateOnWater(Ship ship, boolean aquaticHull, boolean watercraftSkill) {
        return canOperateOnWater(ship, aquaticHull) && watercraftSkill;
    }

    public static boolean propulsionJetsUsableInAtmosphere() {
        return false;
    }
}
