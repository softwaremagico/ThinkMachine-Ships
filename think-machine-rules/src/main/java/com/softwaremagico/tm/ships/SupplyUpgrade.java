package com.softwaremagico.tm.ships;

/** Duration and equipment for the five life-support supply upgrades. */
public enum SupplyUpgrade {
    RUN(1, "1 month"), CRUISE(2, "2 months"), EXPEDITION(3, "4 months"),
    VOYAGE(4, "6 months"), DEEP_SPACE(5, "1 year");

    private final int grade;
    private final String duration;
    SupplyUpgrade(int grade, String duration) {
        this.grade = grade;
        this.duration = duration;
    }

    public String duration() { return duration; }
    public Equipment equipment(Ship ship) { return EquipmentCatalog.extendedSupplies(ship, grade); }
}
