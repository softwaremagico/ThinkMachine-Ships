package com.softwaremagico.tm.ships;

import static com.softwaremagico.tm.ships.Shipyard.Category;

/** Costed equipment from chapter 2 of the manual. */
public final class EquipmentCatalog {
    private EquipmentCatalog() {
    }

    public enum Sensor {
        RADAR(4, 5, 1, 500, 200),
        LASER_RADAR(5, 5, 1, 750, 200),
        DENSITOMETER(5, 5, 2, 750, 200),
        INFRARED(5, 7, 2, 1000, 200),
        EMS(6, 8, 2, 2000, 200),
        NEUTRINO(7, 10, 3, 5000, 500),
        PSYCHIC(8, 10, 6, 30000, 2000);

        private final int tech, maxLevel, hp, basePrice, levelPrice;

        Sensor(int tech, int maxLevel, int hp, int basePrice, int levelPrice) {
            this.tech = tech;
            this.maxLevel = maxLevel;
            this.hp = hp;
            this.basePrice = basePrice;
            this.levelPrice = levelPrice;
        }

        public Equipment atLevel(int level) {
            requireRange(level, 1, maxLevel);
            return item(name(), Category.SENSORS, tech, hp, basePrice + levelPrice * level, true);
        }
    }

    public enum Shield {
        DWARF(4, 2, 7500, 2, 0, 5),
        VAMBRACE(5, 6, 15000, 2, 2, 10),
        STANDARD(6, 12, 30000, 3, 3, 15),
        ASSAULT(7, 30, 60000, 4, 4, 20),
        BATTLE(8, 80, 120000, 5, 5, 25);

        private final int tech, hp, price, armor, armorDice, vitality;

        Shield(int tech, int hp, int price, int armor, int armorDice, int vitality) {
            this.tech = tech;
            this.hp = hp;
            this.price = price;
            this.armor = armor;
            this.armorDice = armorDice;
            this.vitality = vitality;
        }

        public Equipment equipment(Ship ship) {
            if (!ship.military() && ordinal() > STANDARD.ordinal()) {
                throw new IllegalArgumentException("Civilian ships cannot install this shield");
            }
            return item(name(), Category.SHIELDS, tech, hp, price, true);
        }

        public int armor() { return armor; }
        public int armorDice() { return armorDice; }
        public int vitality() { return vitality; }
    }

    public enum Armor {
        LIGHT(4, 1, 500, 2, 0),
        REINFORCED(5, 2, 1000, 2, 2),
        COMBAT(6, 4, 2000, 3, 3),
        ASSAULT(7, 6, 4000, 4, 4),
        BATTLE(8, 10, 8000, 5, 5);

        private final int tech, hp, price, armor, armorDice;
        Armor(int tech, int hp, int price, int armor, int armorDice) {
            this.tech = tech;
            this.hp = hp;
            this.price = price;
            this.armor = armor;
            this.armorDice = armorDice;
        }
        public Equipment equipment(Ship ship) {
            if (!ship.military() && ordinal() > COMBAT.ordinal()) {
                throw new IllegalArgumentException("Civilian ships cannot install this armor");
            }
            int dm = ship.size().damageModifier();
            return item(name(), Category.CONSTRUCTION, tech, hp * dm, price * dm, true);
        }
        public int armor() { return armor; }
        public int armorDice() { return armorDice; }
    }

    public static Equipment jumpDrive(Ship ship, int jumps) {
        requireRange(jumps, 1, 5);
        int dm = ship.size().damageModifier();
        return item("Jump drive", Category.PROPULSION, jumps + 3, dm * jumps, 2000 * dm * jumps, true);
    }

    public static Equipment improvedEngines(Ship ship, int improvements) {
        requireRange(improvements, 1, 10);
        int dm = ship.size().damageModifier();
        int tech = 4 + (improvements - 1) / 2;
        return item("Improved engines", Category.PROPULSION, tech, dm * improvements, 1000 * dm * improvements, true);
    }

    public static Equipment maneuverJets(Ship ship, int bonus) {
        // Table allows up to +5 (NT8); the text mentions a +3 baseline but the table is used.
        requireRange(bonus, 1, 5);
        int dm = ship.size().damageModifier();
        return item("Maneuver jets", Category.PROPULSION, bonus + 3, dm * bonus, 500 * dm * bonus, false);
    }

    public static Equipment landingGear(Ship ship) {
        if (ship.size().ordinal() > ShipSize.TRANSPORT.ordinal()) {
            throw new IllegalArgumentException("Ship is too large for landing gear");
        }
        int dm = ship.size().damageModifier();
        return item("Landing gear", Category.CONSTRUCTION, 4, dm, 500 * dm, false);
    }

    /** Anti-friction gel: physical +2D, energy +1D, ignores most atmospheric penalties, 1000 x DM. */
    public static Equipment antiFrictionGel(Ship ship) {
        int dm = java.util.Objects.requireNonNull(ship).size().damageModifier();
        return item("Anti-friction gel", Category.CONSTRUCTION, 4, 0, 1000.0 * dm, false);
    }

    /** The manual also prices an application limited to the stern. */
    public static Equipment sternAntiFrictionGel() {
        return item("Stern anti-friction gel", Category.CONSTRUCTION, 4, 0, 1000, false);
    }

    public static Equipment aquaticHull(Ship ship) {
        if (ship.size().ordinal() > ShipSize.HEAVY_FREIGHTER.ordinal()) {
            throw new IllegalArgumentException("Ship is too large for an aquatic hull");
        }
        int dm = ship.size().damageModifier();
        return item("Aquatic hull", Category.CONSTRUCTION, 4, 2 * dm, 700 * dm, false);
    }

    public static Equipment automation(int hp, int technologyLevel) {
        requireRange(hp, 1, Integer.MAX_VALUE);
        requireRange(technologyLevel, 4, 8);
        return item("Automated systems", Category.AUTOMATION, technologyLevel, hp, 500.0 * hp, false);
    }

    public static Equipment navicom(int level) {
        requireRange(level, 1, 4);
        return item("Navicom", Category.AUTOMATION, level <= 2 ? 5 : 6, 1, 2000 * level, true);
    }

    public static Equipment tractorBeam(int level) {
        requireRange(level, 1, 20);
        int tech = level <= 8 ? 5 : level <= 13 ? 6 : level <= 17 ? 7 : 8;
        return item("Tractor beam", Category.PROPULSION, tech, level, level * 1500, true);
    }

    public static Equipment extendedSupplies(Ship ship, int grade) {
        requireRange(grade, 1, 5);
        int dm = ship.size().damageModifier();
        return item("Extended supplies", Category.LIFE_SUPPORT, grade + 3, grade * dm, 200 * grade * dm, true);
    }

    public static Equipment aerodynamicHull(Ship ship) {
        int dm = ship.size().damageModifier();
        return item("Aerodynamic hull", Category.CONSTRUCTION, 4, dm, 400 * dm, false);
    }

    public static Equipment reinforcedProw(Ship ship) {
        int dm = ship.size().damageModifier();
        return item("Reinforced prow", Category.CONSTRUCTION, 4, 3 * dm, 1500 * dm, false);
    }

    public static Equipment probeLauncher() {
        return item("Probe launcher", Category.SENSORS, 5, 1, 200, true);
    }

    public static Equipment decoys(int extraCapacityIncrements) {
        requireRange(extraCapacityIncrements, 0, 1000000);
        return item("Decoys", Category.SENSORS, 4, 1 + extraCapacityIncrements * 0.5,
                1000 + extraCapacityIncrements * 200.0, true);
    }

    public static Equipment ecm(int level) {
        // The table lists levels up to eight; the text mentioned six.
        requireRange(level, 1, 8);
        int tech = level <= 6 ? 4 + (level - 1) / 2 : level;
        return item("ECM", Category.SENSORS, tech, 1, 2500 * level, true);
    }

    public static Equipment propulsionJets(Ship ship, int bonus) {
        requireRange(bonus, 1, 2);
        return item("Propulsion jets", Category.PROPULSION, 5,
                java.util.Objects.requireNonNull(ship).size().damageModifier() * bonus / 4.0, 100 * bonus, false);
    }

    public static Equipment quantumDetonator(Ship ship, boolean triggeredByBoarding) {
        int dm = java.util.Objects.requireNonNull(ship).size().damageModifier();
        return item("Quantum detonator", Category.WEAPONS, triggeredByBoarding ? 6 : 5, dm, 500 * dm, true);
    }

    public static Equipment hullElectrification(Ship ship) {
        int dm = java.util.Objects.requireNonNull(ship).size().damageModifier();
        return item("Hull electrification", Category.CONSTRUCTION, 5, dm, 500, true);
    }

    /** The manual does not give a technology level for afterburners; the caller must supply one. */
    public static Equipment afterburner(Ship ship, int technologyLevel, boolean doubleUses, int refills) {
        java.util.Objects.requireNonNull(ship);
        if (ship.size().ordinal() > ShipSize.FREIGHTER.ordinal() || refills < 0 || technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Invalid afterburner configuration");
        }
        return item("Afterburner", Category.PROPULSION, technologyLevel, doubleUses ? 6 : 4,
                700.0 + (doubleUses ? 200 : 0) + 100.0 * refills, true);
    }

    public static Equipment nanoengineers() {
        return item("Nanoengineers", Category.CONSTRUCTION, 8, 4, 1000000, true);
    }

    public static Equipment mineLayer(int additionalCapacityIncrements, boolean selective) {
        if (additionalCapacityIncrements < 0) {
            throw new IllegalArgumentException("Invalid extra ammunition capacity");
        }
        double hp = 80.0 + 30.0 * additionalCapacityIncrements;
        double price = (10000.0 + 2000.0 * additionalCapacityIncrements) * (selective ? 2 : 1);
        return new Equipment("Mine layer", Category.WEAPONS, selective ? 5 : 4, hp, price, true, true, false);
    }

    private static Equipment item(String name, Category category, int tech, double hp, double price, boolean miniaturizable) {
        return new Equipment(name, category, tech, hp, price, false, miniaturizable, false);
    }

    private static void requireRange(int value, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException("Value outside permitted range");
        }
    }
}
