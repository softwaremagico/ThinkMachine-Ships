package com.softwaremagico.tm.ships;

/** Duration and equipment for the five life-support supply upgrades. */
public enum SupplyUpgrade {
    RUN(1, "1 month", 4), CRUISE(2, "2 months", 8), EXPEDITION(3, "4 months", 16),
    VOYAGE(4, "6 months", 24), DEEP_SPACE(5, "1 year", 52);

    private final int grade;
    private final String duration;
    private final int approximateWeeks;
    SupplyUpgrade(int grade, String duration, int approximateWeeks) {
        this.grade = grade;
        this.duration = duration;
        this.approximateWeeks = approximateWeeks;
    }

    public String duration() { return duration; }
    public int approximateWeeks() { return approximateWeeks; }
    public Equipment equipment(Ship ship) { return EquipmentCatalog.extendedSupplies(ship, grade); }
}
