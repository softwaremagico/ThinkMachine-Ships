package com.softwaremagico.tm.ships;

/** Damage accumulated by one installed system; its threshold can differ from the hull DM for weapons. */
public record SystemDamageState(double threshold, double damage) {
    public SystemDamageState {
        if (!Double.isFinite(threshold) || threshold <= 0 || !Double.isFinite(damage) || damage < 0) {
            throw new IllegalArgumentException("Invalid system damage state");
        }
    }

    /** Most systems use the ship DM; cargo and individual weapons have their own thresholds. */
    public static SystemDamageState forSystem(ShipDesign design, SystemEffects.System system) {
        return switch (java.util.Objects.requireNonNull(system)) {
            case CARGO -> new SystemDamageState(design.internalCargo(), 0);
            case WEAPON -> throw new IllegalArgumentException("Use the individual weapon's installed HP");
            default -> new SystemDamageState(design.hull().size().damageModifier(), 0);
        };
    }

    public static SystemDamageState forWeapon(Equipment weapon) {
        if (!java.util.Objects.requireNonNull(weapon).weapon()) {
            throw new IllegalArgumentException("Equipment is not a weapon");
        }
        return new SystemDamageState(weapon.installedHp(), 0);
    }

    public CombatRules.Damage grade() {
        return CombatRules.systemDamage(damage, threshold);
    }

    public SystemDamageState hit(double amount) {
        if (!Double.isFinite(amount) || amount < 0 || grade() == CombatRules.Damage.DESTROYED) {
            throw new IllegalArgumentException("Invalid damage or destroyed system");
        }
        return new SystemDamageState(threshold, damage + amount);
    }

    /** An EMP location hit raises the system damage by one grade, up to destroyed. */
    public SystemDamageState damageOneGrade() {
        return grade() == CombatRules.Damage.DESTROYED ? this : hit(threshold);
    }

    /** A completed repair removes one grade; destroyed equipment must instead be replaced. */
    public SystemDamageState repairOneGrade() {
        if (grade() == CombatRules.Damage.INTACT || grade() == CombatRules.Damage.DESTROYED) {
            throw new IllegalStateException("System is intact or must be replaced");
        }
        return new SystemDamageState(threshold, Math.max(0, damage - threshold));
    }

    public SystemDamageState replace() {
        return new SystemDamageState(threshold, 0);
    }
}
