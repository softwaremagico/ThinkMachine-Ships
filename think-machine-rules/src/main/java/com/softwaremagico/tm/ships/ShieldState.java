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

    /** Resistance increases by one per successful calibration, or two on a critical success. */
    public record Calibration(int successes) {
        public Calibration {
            if (successes < 0) {
                throw new IllegalArgumentException("Successes cannot be negative");
            }
        }
        public int resistanceBonus() { return successes; }
    }

    /** Calibration accumulates on hits during a turn and expires at the next turn. */
    public record TurnCalibration(int turn, Calibration calibration) {
        public TurnCalibration {
            if (turn < 1) {
                throw new IllegalArgumentException("Invalid combat turn");
            }
            Objects.requireNonNull(calibration);
        }

        public TurnCalibration afterHit(int currentTurn, int successes, boolean critical) {
            int previous = atTurn(currentTurn).resistanceBonus();
            int bonus = calibrate(successes, critical).resistanceBonus();
            return new TurnCalibration(currentTurn, new Calibration(Math.addExact(previous, bonus)));
        }

        public Calibration atTurn(int currentTurn) {
            if (currentTurn < turn) {
                throw new IllegalArgumentException("Cannot apply calibration to an earlier turn");
            }
            return currentTurn == turn ? calibration : new Calibration(0);
        }
    }

    public static ShieldState charged(EquipmentCatalog.Shield shield) {
        return new ShieldState(shield, shield.vitality());
    }

    public boolean active() { return vitality > 0; }

    /** Phase and temporal cloaking fields deactivate shields completely. */
    public boolean active(CloakingField field, int level) {
        Objects.requireNonNull(field).requireLevel(level);
        return active() && !field.shieldsDisabled();
    }

    /** Calibration adds to resistance; active cloaking fields halve it or cancel it. */
    public double resistance(CloakingField field, int level, Calibration calibration) {
        Objects.requireNonNull(field).requireLevel(level);
        Objects.requireNonNull(calibration);
        return field.shieldsDisabled()
                ? 0
                : shield.armor() * field.shieldResistanceMultiplier() + calibration.resistanceBonus();
    }

    /** Calibration lasts one turn and adds to the shield resistance. */
    public static Calibration calibrate(int successes, boolean critical) {
        if (successes < 0 || (critical && successes == 0)) {
            throw new IllegalArgumentException("Invalid calibration result");
        }
        return new Calibration(successes == 0 ? 0 : critical ? 2 : 1);
    }

    public static int calibratedResistance(EquipmentCatalog.Shield shield, Calibration calibration) {
        return shield.armor() + Objects.requireNonNull(calibration).resistanceBonus();
    }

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
        return applyHit(damageAfterArmor, physical || !active());
    }

    /** Inactive shields caused by a cloaking field cannot block the hit either. */
    public HitResult resolveHit(double damageAfterArmor, CloakingField field, int level) {
        return resolveHit(damageAfterArmor, false, field, level);
    }

    public HitResult resolveHit(double damageAfterArmor, boolean physical, CloakingField field, int level) {
        return applyHit(damageAfterArmor, !active(field, level) || physical);
    }

    private HitResult applyHit(double damageAfterArmor, boolean bypassShield) {
        if (!Double.isFinite(damageAfterArmor) || damageAfterArmor < 0) {
            throw new IllegalArgumentException("Invalid damage");
        }
        if (bypassShield) {
            return new HitResult(this, damageAfterArmor, false);
        }
        return new HitResult(hit(damageAfterArmor), 0, true);
    }
}
