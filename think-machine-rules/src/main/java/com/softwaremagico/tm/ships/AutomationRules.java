package com.softwaremagico.tm.ships;

import java.util.Set;

/** Restrictions on automated systems (manual pp. 6-7). */
public final class AutomationRules {
    public enum System { AUTO_GUNNER, COMBAT_PILOT, DATA_ANALYST, AUTOPILOT, MAPPER, NAVICOM }

    private static final Set<System> CHURCH_FORBIDDEN = Set.of(System.AUTO_GUNNER, System.COMBAT_PILOT);

    private AutomationRules() { }

    /** The auto-gunner and combat-pilot tables mark technology levels 5 and 6 as forbidden. */
    public static boolean forbiddenByChurch(System system, int technologyLevel) {
        java.util.Objects.requireNonNull(system);
        if (technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Invalid technology level");
        }
        return technologyLevel >= 5 && CHURCH_FORBIDDEN.contains(system);
    }

    /** Only the auto-gunner requires a weapon lock. */
    public static boolean usable(System system, boolean locked) {
        return java.util.Objects.requireNonNull(system) != System.AUTO_GUNNER || locked;
    }

    public static boolean manualOverrideAlwaysAvailable() {
        return true;
    }
}
