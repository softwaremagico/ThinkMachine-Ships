package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Shield vitality after armor has been resolved externally. */
public record ShieldState(EquipmentCatalog.Shield shield, double vitality) {
    public record HitResult(ShieldState shield, double hullDamage, boolean blocked) { }
    public ShieldState {
        Objects.requireNonNull(shield);
        if (!Double.isFinite(vitality) || vitality < 0 || vitality > shield.vitality()) {
            throw new IllegalArgumentException("Invalid shield vitality");
        }
    }

    public static ShieldState charged(EquipmentCatalog.Shield shield) {
        return new ShieldState(shield, shield.vitality());
    }

    public boolean active() { return vitality > 0; }

    /** A hit that depletes an active shield is still blocked completely. */
    public ShieldState hit(double damageAfterArmor) {
        if (!Double.isFinite(damageAfterArmor) || damageAfterArmor < 0 || !active()) {
            throw new IllegalArgumentException("Invalid damage or inactive shield");
        }
        return new ShieldState(shield, Math.max(0, vitality - damageAfterArmor));
    }

    public ShieldState recharge(double hours) {
        if (!Double.isFinite(hours) || hours < 0) {
            throw new IllegalArgumentException("Invalid recharge time");
        }
        return new ShieldState(shield, Math.min(shield.vitality(), vitality + hours * shield.vitality() / 10));
    }

    /** Physical attacks bypass shields; an active shield completely blocks its final hit. */
    public HitResult resolveHit(double damageAfterArmor, boolean physical) {
        if (!Double.isFinite(damageAfterArmor) || damageAfterArmor < 0) {
            throw new IllegalArgumentException("Invalid damage");
        }
        if (physical || !active()) {
            return new HitResult(this, damageAfterArmor, false);
        }
        return new HitResult(hit(damageAfterArmor), 0, true);
    }
}
