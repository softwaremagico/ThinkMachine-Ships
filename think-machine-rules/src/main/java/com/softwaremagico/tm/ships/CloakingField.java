package com.softwaremagico.tm.ships;

/** Cloaking fields in chapter 2. Level is limited to 1–3. */
public enum CloakingField {
    SPECTRAL(6, 4000, -2, -3, 0, false),
    GRAVITIC(6, 5000, -1, -1, -3, false),
    PHASE(7, 10000, -2, -3, -3, true),
    TEMPORAL(8, 20000, -2, -1, -1, true);

    private final int tech, pricePerDm, visual, lightSensor, otherSensor;
    private final boolean shieldsDisabled;
    CloakingField(int tech, int pricePerDm, int visual, int lightSensor, int otherSensor, boolean shieldsDisabled) {
        this.tech = tech;
        this.pricePerDm = pricePerDm;
        this.visual = visual;
        this.lightSensor = lightSensor;
        this.otherSensor = otherSensor;
        this.shieldsDisabled = shieldsDisabled;
    }

    public Equipment equipment(Ship ship, int level) {
        checkLevel(level);
        int dm = java.util.Objects.requireNonNull(ship).size().damageModifier();
        return new Equipment(name(), Shipyard.Category.STEALTH, tech, dm * level,
                (double) pricePerDm * dm * level, false, true, false);
    }

    public int visualModifier(int level) { checkLevel(level); return visual * level; }
    public int lightSensorModifier(int level) { checkLevel(level); return lightSensor * level; }
    public int otherSensorModifier(int level) { checkLevel(level); return otherSensor * level; }
    public boolean shieldsDisabled() { return shieldsDisabled; }
    public double shieldResistanceMultiplier() { return shieldsDisabled ? 0 : 0.5; }

    public static void requireLevel(int level) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Cloaking field level must be 1–3");
        }
    }

    private static void checkLevel(int level) {
        requireLevel(level);
    }
}
