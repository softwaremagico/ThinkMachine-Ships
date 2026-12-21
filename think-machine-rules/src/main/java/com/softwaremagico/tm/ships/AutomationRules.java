package com.softwaremagico.tm.ships;

import java.util.Set;

/** Restrictions on automated systems (manual pp. 6-7). */
public final class AutomationRules {
    public enum System { AUTO_GUNNER, COMBAT_PILOT, DATA_ANALYST, AUTOPILOT, MAPPER, NAVICOM }

    private static final Set<System> CHURCH_FORBIDDEN = Set.of(System.AUTO_GUNNER, System.COMBAT_PILOT);

    private AutomationRules() { }

    /** Church doctrine forbids artificial minds that fight or pilot in combat. */
    public static boolean forbiddenByChurch(System system, boolean churchDoctrine) {
        return churchDoctrine && CHURCH_FORBIDDEN.contains(java.util.Objects.requireNonNull(system));
    }

    /** Automated systems must be locked before use and can always be shut down manually. */
    public static boolean usable(System system, boolean locked) {
        java.util.Objects.requireNonNull(system);
        return locked;
    }

    public static boolean manualOverrideAlwaysAvailable() {
        return true;
    }
}
