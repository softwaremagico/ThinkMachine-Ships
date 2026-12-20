package com.softwaremagico.tm.ships;

import java.util.EnumMap;
import java.util.Map;

/** Published faction technology profiles; capacity and military status are not specified by the table. */
public enum ShipyardTechnology {
    HAZAT(5, 6, 7, 6, 6, 6, 6, 5),
    DECADOS(6, 7, 6, 6, 6, 5, 5, 6),
    HAWKWOOD(6, 6, 6, 6, 5, 6, 7, 5),
    AL_MALIK(6, 6, 6, 6, 5, 6, 5, 7),
    LI_HALAN(5, 7, 6, 6, 5, 7, 5, 5),
    DELPHIAT(5, 5, 6, 6, 6, 6, 6, 6),
    CHARIOTEERS(6, 6, 7, 6, 6, 7, 6, 6);

    private final Map<Shipyard.Category, Integer> levels;

    ShipyardTechnology(int automation, int sensors, int construction, int lifeSupport,
                       int propulsion, int weapons, int shields, int stealth) {
        EnumMap<Shipyard.Category, Integer> values = new EnumMap<>(Shipyard.Category.class);
        values.put(Shipyard.Category.AUTOMATION, automation);
        values.put(Shipyard.Category.SENSORS, sensors);
        values.put(Shipyard.Category.CONSTRUCTION, construction);
        values.put(Shipyard.Category.LIFE_SUPPORT, lifeSupport);
        values.put(Shipyard.Category.PROPULSION, propulsion);
        values.put(Shipyard.Category.WEAPONS, weapons);
        values.put(Shipyard.Category.SHIELDS, shields);
        values.put(Shipyard.Category.STEALTH, stealth);
        levels = Map.copyOf(values);
    }

    public Shipyard shipyard(boolean military, int maxDamageModifier) {
        return new Shipyard(military, maxDamageModifier, levels);
    }
}
