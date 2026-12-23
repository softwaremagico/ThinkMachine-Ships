package com.softwaremagico.tm.ships;

import java.util.List;
import java.util.Objects;

/** A hull and its installed systems. */
public record ShipDesign(Ship hull, List<Equipment> equipment) {
    public ShipDesign {
        Objects.requireNonNull(hull);
        equipment = List.copyOf(equipment);
        if (equipment.stream().mapToDouble(Equipment::installedHp).sum() > hull.hp()) {
            throw new IllegalArgumentException("Installed equipment exceeds hull HP");
        }
        if (equipment.stream().filter(e -> e.category() == Shipyard.Category.SHIELDS).count() > 1) {
            throw new IllegalArgumentException("A ship can have only one shield");
        }
        if (has(equipment, "Combat pilot", Shipyard.Category.AUTOMATION)
                && !has(equipment, "Autopilot", Shipyard.Category.AUTOMATION)) {
            throw new IllegalArgumentException("Combat pilot requires an autopilot");
        }
        if (has(equipment, "SPECTRAL", Shipyard.Category.STEALTH)
                && has(equipment, "GRAVITIC", Shipyard.Category.STEALTH)) {
            throw new IllegalArgumentException("Spectral and gravitic fields cannot be combined");
        }
        if (!hull.military() && (has(equipment, "ASSAULT", Shipyard.Category.SHIELDS)
                || has(equipment, "BATTLE", Shipyard.Category.SHIELDS)
                || has(equipment, "ASSAULT", Shipyard.Category.CONSTRUCTION)
                || has(equipment, "BATTLE", Shipyard.Category.CONSTRUCTION))) {
            throw new IllegalArgumentException("Civilian ships cannot install assault or battle armor or shields");
        }
        if (has(equipment, "Landing gear", Shipyard.Category.CONSTRUCTION)
                && hull.size().ordinal() > ShipSize.TRANSPORT.ordinal()) {
            throw new IllegalArgumentException("Ship is too large for landing gear");
        }
        if (has(equipment, "Aquatic hull", Shipyard.Category.CONSTRUCTION)
                && hull.size().ordinal() > ShipSize.HEAVY_FREIGHTER.ordinal()) {
            throw new IllegalArgumentException("Ship is too large for an aquatic hull");
        }
        for (Equipment item : equipment) {
            Equipment expected = expectedHullEquipment(hull, item);
            if (expected != null && !item.equals(item.supertechnology() ? expected.miniaturized() : expected)) {
                throw new IllegalArgumentException("Hull-dependent equipment has incorrect HP or price: " + item.name());
            }
            validateBay(hull, item);
            validateCloakingField(hull, item);
            validateShield(hull, item);
            validateAuxiliaryEquipment(hull, item);
        }
        validateExpansions(hull, equipment);
        crewRequirements(hull, equipment);
        validatePropulsion(hull, equipment);
        if (equipment.stream().filter(item -> isPropulsion(item, "Propulsion jets"))
                .mapToDouble(Equipment::hp).sum() * 4 > 2 * hull.size().damageModifier()) {
            throw new IllegalArgumentException("Propulsion jets exceed the +2 bonus limit");
        }
    }

    private static boolean isPropulsion(Equipment item, String name) {
        return item.category() == Shipyard.Category.PROPULSION && item.name().equals(name);
    }

    private static void validateAuxiliaryEquipment(Ship hull, Equipment item) {
        int dm = hull.size().damageModifier();
        Equipment expected;
        if (isPropulsion(item, "Propulsion jets")) {
            int bonus = discreteQuantity(item.hp() * 4 / dm, 1, 2, item.name());
            expected = EquipmentCatalog.propulsionJets(hull, bonus);
        } else if (isPropulsion(item, "Afterburner")) {
            boolean doubleUses = item.hp() == 6;
            int refills = discreteQuantity((item.price() - (doubleUses ? 900 : 700)) / 100,
                    0, Integer.MAX_VALUE, item.name());
            expected = EquipmentCatalog.afterburner(hull, item.technologyLevel(), doubleUses, refills);
        } else if (item.category() == Shipyard.Category.LIFE_SUPPORT && item.name().equals("Extended supplies")) {
            int grade = discreteQuantity(item.hp() / dm, 1, 5, item.name());
            expected = EquipmentCatalog.extendedSupplies(hull, grade);
        } else if (item.category() == Shipyard.Category.AUTOMATION && item.name().equals("Combat pilot")) {
            int skill = discreteQuantity(item.price() / (300 * dm), 3, 13, item.name());
            expected = AutomationCatalog.combatPilot(hull, skill);
        } else if (item.category() == Shipyard.Category.WEAPONS && item.name().equals("Quantum detonator")) {
            expected = EquipmentCatalog.quantumDetonator(hull, item.technologyLevel() == 6);
        } else if (item.category() == Shipyard.Category.CONSTRUCTION && item.name().equals("Hull electrification")) {
            expected = EquipmentCatalog.hullElectrification(hull);
        } else {
            return;
        }
        if (!item.equals(item.supertechnology() ? expected.miniaturized() : expected)) {
            throw new IllegalArgumentException("Invalid equipment for this hull: " + item.name());
        }
    }

    private static int discreteQuantity(double quantity, int min, int max, String name) {
        if (quantity < min || quantity > max || quantity != Math.rint(quantity)) {
            throw new IllegalArgumentException("Invalid equipment quantity: " + name);
        }
        return (int) quantity;
    }

    private static void validatePropulsion(Ship hull, List<Equipment> equipment) {
        String[] names = {"Improved engines", "Jump drive", "Maneuver jets"};
        for (String name : names) {
            int total = 0;
            int highestTechnology = 0;
            for (Equipment item : equipment) {
                if (!item.name().equals(name) || item.category() != Shipyard.Category.PROPULSION) {
                    continue;
                }
                double quantity = item.hp() / hull.size().damageModifier();
                if (quantity != Math.rint(quantity) || quantity < 1 || quantity > 10) {
                    throw new IllegalArgumentException("Invalid propulsion upgrade: " + name);
                }
                int count = (int) quantity;
                Equipment expected = switch (name) {
                    case "Improved engines" -> EquipmentCatalog.improvedEngines(hull, count);
                    case "Jump drive" -> EquipmentCatalog.jumpDrive(hull, count);
                    default -> EquipmentCatalog.maneuverJets(hull, count);
                };
                if (!item.equals(item.supertechnology() ? expected.miniaturized() : expected)) {
                    throw new IllegalArgumentException("Invalid propulsion upgrade: " + name);
                }
                total = Math.addExact(total, count);
                highestTechnology = Math.max(highestTechnology, item.technologyLevel());
            }
            if (total > 0) {
                int limit = switch (name) {
                    case "Improved engines" -> 2 * (highestTechnology - 3);
                    case "Jump drive" -> highestTechnology - 3;
                    default -> highestTechnology - 3;
                };
                if (total > limit) {
                    throw new IllegalArgumentException("Propulsion upgrades exceed technology limit: " + name);
                }
            }
        }
    }

    private static CrewRules.Requirements crewRequirements(Ship hull, List<Equipment> equipment) {
        int total = 0;
        int maxTech = 4;
        for (Equipment item : equipment) {
            if (!item.name().equals("Automated systems") || item.category() != Shipyard.Category.AUTOMATION) {
                continue;
            }
            if (item.hp() > Integer.MAX_VALUE || item.hp() != Math.rint(item.hp())) {
                throw new IllegalArgumentException("Invalid automation HP");
            }
            int hp = (int) item.hp();
            if (!item.equals(EquipmentCatalog.automation(hp, item.technologyLevel()))) {
                throw new IllegalArgumentException("Invalid automated system");
            }
            total = Math.addExact(total, hp);
            maxTech = Math.max(maxTech, item.technologyLevel());
        }
        return CrewRules.automatedRequirements(hull.size(), total, maxTech);
    }

    /** Minimum operating crew after automation; weapons add their own gunners. */
    public CrewRules.Requirements crewRequirements() {
        return crewRequirements(hull, equipment);
    }

    public int minimumCrew() {
        return Math.addExact(crewRequirements().total(), CrewRules.gunners(this));
    }

    public double minimumCrewMonthlyPay(CrewRules.Quality quality, boolean captain) {
        return crewRequirements().monthlyPay(quality, CrewRules.gunners(this), captain);
    }

    private static void validateExpansions(Ship hull, List<Equipment> equipment) {
        for (ExpansionRules.Type type : ExpansionRules.Type.values()) {
            List<Equipment> expansions = equipment.stream()
                    .filter(item -> item.name().equals(type.name()))
                    .toList();
            if (expansions.isEmpty()) {
                continue;
            }
            int totalHp = 0;
            int maxTech = 4;
            for (Equipment item : expansions) {
                if (item.hp() > Integer.MAX_VALUE || item.hp() != Math.rint(item.hp())) {
                    throw new IllegalArgumentException("Invalid expansion HP: " + type);
                }
                int hp = (int) item.hp();
                Equipment expected = ExpansionRules.create(hull, type, item.technologyLevel(), hp).equipment();
                if (!item.equals(expected)) {
                    throw new IllegalArgumentException("Invalid expansion: " + type);
                }
                totalHp = Math.addExact(totalHp, hp);
                maxTech = Math.max(maxTech, item.technologyLevel());
            }
            ExpansionRules.create(hull, type, maxTech, totalHp);
        }
    }

    private static boolean has(List<Equipment> equipment, String name, Shipyard.Category category) {
        return equipment.stream().anyMatch(e -> e.name().equals(name) && e.category() == category);
    }

    private static void validateBay(Ship hull, Equipment item) {
        if (item.category() != Shipyard.Category.CONSTRUCTION) {
            return;
        }
        for (Bay.Type type : Bay.Type.values()) {
            for (Bay.Size size : Bay.Size.values()) {
                if (item.name().equals(type + " bay " + size)) {
                    if (!item.equals(Bay.equipment(hull, type, size))) {
                        throw new IllegalArgumentException("Invalid bay: " + item.name());
                    }
                    return;
                }
            }
        }
    }

    private static void validateCloakingField(Ship hull, Equipment item) {
        if (item.category() != Shipyard.Category.STEALTH) {
            return;
        }
        for (CloakingField field : CloakingField.values()) {
            if (item.name().equals(field.name())) {
                double level = item.hp() / hull.size().damageModifier();
                if (level != Math.rint(level) || level < 1 || level > 3) {
                    throw new IllegalArgumentException("Invalid cloaking field level for this hull");
                }
                Equipment expected = field.equipment(hull, (int) level);
                if (!item.equals(item.supertechnology() ? expected.miniaturized() : expected)) {
                    throw new IllegalArgumentException("Invalid cloaking field: " + item.name());
                }
                return;
            }
        }
    }

    private static void validateShield(Ship hull, Equipment item) {
        if (item.category() != Shipyard.Category.SHIELDS) {
            return;
        }
        for (EquipmentCatalog.Shield shield : EquipmentCatalog.Shield.values()) {
            if (item.name().equals(shield.name())) {
                Equipment expected = shield.equipment(hull);
                if (!item.equals(item.supertechnology() ? expected.miniaturized() : expected)) {
                    throw new IllegalArgumentException("Invalid shield: " + item.name());
                }
                return;
            }
        }
    }

    private static Equipment expectedHullEquipment(Ship hull, Equipment item) {
        if (item.category() != Shipyard.Category.CONSTRUCTION) {
            return null;
        }
        for (EquipmentCatalog.Armor armor : EquipmentCatalog.Armor.values()) {
            if (armor.name().equals(item.name())) {
                return armor.equipment(hull);
            }
        }
        return switch (item.name()) {
            case "Landing gear" -> EquipmentCatalog.landingGear(hull);
            case "Aquatic hull" -> EquipmentCatalog.aquaticHull(hull);
            case "Aerodynamic hull" -> EquipmentCatalog.aerodynamicHull(hull);
            case "Reinforced prow" -> EquipmentCatalog.reinforcedProw(hull);
            case "Anti-friction gel" -> EquipmentCatalog.antiFrictionGel(hull);
            default -> null;
        };
    }

    public double usedHp() {
        return equipment.stream().mapToDouble(Equipment::installedHp).sum();
    }

    public double price() {
        return hull.basePrice() + equipment.stream().mapToDouble(Equipment::installedPrice).sum();
    }

    public double weaponPrice() {
        return equipment.stream().filter(Equipment::weapon).mapToDouble(Equipment::installedPrice).sum();
    }

    public double weaponHp() {
        return equipment.stream().filter(Equipment::weapon).mapToDouble(Equipment::installedHp).sum();
    }

    /** The manual does not state whether the 20% limit refers to price or HP. */
    public boolean compliesWithCivilianWeaponLimit(WeaponLimitBasis basis) {
        Objects.requireNonNull(basis);
        if (hull.military()) {
            return true;
        }
        return switch (basis) {
            case PRICE -> weaponPrice() <= price() * 0.2;
            case HULL_HP -> weaponHp() <= hull.hp() * 0.2;
        };
    }

    public enum WeaponLimitBasis { PRICE, HULL_HP }

    /** Explicit validation because the manual does not say whether the 20% refers to price or HP. */
    public void validateWeaponLimit(WeaponLimitBasis basis) {
        if (!compliesWithCivilianWeaponLimit(java.util.Objects.requireNonNull(basis))) {
            throw new IllegalArgumentException("Civilian armament exceeds the 20% limit (" + basis + ")");
        }
    }

    public double constructionTimeHp() {
        return equipment.stream().mapToDouble(Equipment::constructionTimeHp).sum();
    }

    /** Base maneuverability plus permanent maneuver jets and any temporary propulsion bonus. */
    public int maneuverability(boolean propulsionJetsActive, boolean afterburnerActive) {
        int total = hull.maneuver();
        for (Equipment item : equipment) {
            if (isPropulsion(item, "Maneuver jets")) {
                double bonus = item.installedHp() / hull.size().damageModifier();
                total += (int) Math.rint(bonus);
            } else if (propulsionJetsActive && isPropulsion(item, "Propulsion jets")) {
                double bonus = item.installedHp() * 4.0 / hull.size().damageModifier();
                total += (int) Math.rint(bonus);
            }
        }
        if (afterburnerActive && equipment.stream().anyMatch(item -> isPropulsion(item, "Afterburner"))) {
            total += 2;
        }
        return total;
    }

    /** Base SOL plus 2% per improved-engine installation. */
    public int speedPercent() {
        if (hull.station()) {
            return 0;
        }
        int speed = hull.speedPercent();
        for (Equipment item : equipment) {
            if (isPropulsion(item, "Improved engines")) {
                speed += 2 * (int) Math.rint(item.hp() / hull.size().damageModifier());
            }
        }
        return speed;
    }

    public int jumpCount() {
        int jumps = 0;
        for (Equipment item : equipment) {
            if (isPropulsion(item, "Jump drive")) {
                jumps += (int) Math.rint(item.hp() / hull.size().damageModifier());
            }
        }
        return jumps;
    }

    /** Internal cargo capacity, including installed internal cargo expansions, in tons. */
    public double internalCargo() {
        return hull.cargo() + expansionHp(ExpansionRules.Type.INTERNAL_CARGO) * 10;
    }

    /** Additional cargo carried externally, in tons. */
    public double externalCargo() {
        return expansionHp(ExpansionRules.Type.EXTERNAL_CARGO) * 20;
    }

    /** Passenger capacity after life-support expansions. */
    public double passengers() {
        return hull.passengers() + expansionHp(ExpansionRules.Type.PASSENGERS) * 5;
    }

    /** Hull vitality after reinforced-hull expansions. */
    public double vitality() {
        return hull.vitality() + expansionHp(ExpansionRules.Type.REINFORCED_HULL);
    }

    /** Remaining hull vitality after damage (not below zero). */
    public double remainingVitality(double damageTaken) {
        if (!Double.isFinite(damageTaken) || damageTaken < 0) {
            throw new IllegalArgumentException("Invalid damage");
        }
        return Math.max(0, vitality() - damageTaken);
    }

    /** Critical vitality applies to the last four hull vitality points. */
    public CriticalVitality criticalVitality(double damageTaken) {
        return CriticalVitality.forDamage(vitality(), damageTaken);
    }

    private double expansionHp(ExpansionRules.Type type) {
        return equipment.stream().filter(item -> item.name().equals(type.name()))
                .mapToDouble(Equipment::hp).sum();
    }

    /** Published upgrade durations replace the standard two weeks; months are taken as four weeks. */
    public int supplyWeeks() {
        return supplyUpgrade().map(SupplyUpgrade::approximateWeeks).orElse(RemoteSystems.STANDARD_SUPPLY_WEEKS);
    }

    /** The highest installed upgrade supplies the ship for its published duration. */
    public java.util.Optional<SupplyUpgrade> supplyUpgrade() {
        int highestGrade = 0;
        for (Equipment item : equipment) {
            if (item.category() == Shipyard.Category.LIFE_SUPPORT && item.name().equals("Extended supplies")) {
                int grade = (int) (item.hp() / hull.size().damageModifier());
                highestGrade = Math.max(highestGrade, grade);
            }
        }
        return highestGrade == 0 ? java.util.Optional.empty()
                : java.util.Optional.of(SupplyUpgrade.values()[highestGrade - 1]);
    }

    public boolean canInstallAt(Shipyard yard) {
        return equipment.stream().allMatch(e -> yard.canInstall(e.category(), e.effectiveTechnologyLevel()));
    }
}
