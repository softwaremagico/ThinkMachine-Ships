package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Crew requirements and monthly pay, excluding gunners and the captain's supplement. */
public final class CrewRules {
    public enum Quality {
        INEXPERIENCED(6, 0), NOVICE(10, 0.5), VETERAN(12, 1), ELITE(14, 2);

        private final int skill;
        private final double payMultiplier;
        Quality(int skill, double payMultiplier) {
            this.skill = skill;
            this.payMultiplier = payMultiplier;
        }
        public int skill() { return skill; }
        public double payMultiplier() {
            if (this == INEXPERIENCED) {
                throw new IllegalStateException("The manual does not specify inexperienced crew pay");
            }
            return payMultiplier;
        }
        public boolean advances(int d20) {
            checkRoll(d20);
            return switch (this) {
                case INEXPERIENCED -> d20 <= 6;
                case NOVICE -> d20 <= 4;
                case VETERAN -> d20 <= 2;
                case ELITE -> false;
            };
        }
    }

    public record Requirements(int pilots, int navigators, int deckhands, int engineers, int pursers) {
        public int total() { return pilots + navigators + deckhands + engineers + pursers; }
        public double monthlyPay(Quality quality, int gunners, boolean captain) {
            Objects.requireNonNull(quality);
            if (gunners < 0) {
                throw new IllegalArgumentException("Gunners cannot be negative");
            }
            return (pilots * 50 + navigators * 30 + engineers * 60 + pursers * 20 + gunners * 10)
                    * quality.payMultiplier() + deckhands * 4 + (captain ? 50 : 0);
        }
    }

    private CrewRules() { }

    public static Requirements minimum(ShipSize size) {
        return switch (Objects.requireNonNull(size)) {
            case SHUTTLE -> new Requirements(1, 0, 0, 0, 0);
            case FREIGHTER -> new Requirements(1, 1, 0, 0, 0);
            case TRANSPORT -> new Requirements(1, 1, 14, 4, 0);
            case HEAVY_FREIGHTER -> new Requirements(2, 2, 39, 6, 1);
            case LINER -> new Requirements(4, 4, 132, 8, 2);
            case TITAN -> new Requirements(6, 6, 472, 12, 4);
        };
    }

    /** One gunner per weapon, plus the extra crew required by heavy weapons. */
    public static int gunners(ShipDesign design) {
        java.util.Objects.requireNonNull(design);
        int total = 0;
        for (Equipment item : design.equipment()) {
            if (item.category() != Shipyard.Category.WEAPONS) {
                continue;
            }
            for (Weapon weapon : Weapon.values()) {
                if (weapon.name().equals(item.name())) {
                    total += WeaponOperation.minimumCrew(weapon);
                    break;
                }
            }
        }
        return total;
    }

    /** Deckhands have a fixed gunnery skill when no dedicated gunners are present. */
    public static final int DECKHAND_GUNNERY_SKILL = 8;

    /** Captain pay supplement and the attribute used for fleet initiative. */
    public static final int CAPTAIN_MONTHLY_SUPPLEMENT = 50;
    public static final String CAPTAIN_INITIATIVE_SKILL = "Intelligence + Military (Military Tactics)";

    public static final int LOW_CREW_PENALTY = -4;

    /** Ships can remain operational with at least half the required crew. */
    public static boolean canOperate(int requiredCrew, int availableCrew) {
        if (requiredCrew < 1 || availableCrew < 0) {
            throw new IllegalArgumentException("Invalid crew count");
        }
        return 2L * availableCrew >= requiredCrew;
    }

    public record StaffingEffect(Quality quality, int skillModifier) { }

    /** The caller selects the small-ship rule where applicable. */
    public static StaffingEffect staffingEffect(int requiredCrew, int availableCrew, Quality quality,
                                                  boolean smallShip) {
        Objects.requireNonNull(quality);
        if (!canOperate(requiredCrew, availableCrew)) {
            throw new IllegalArgumentException("Not enough crew to operate the ship");
        }
        if (availableCrew >= requiredCrew) {
            return new StaffingEffect(quality, 0);
        }
        if (smallShip) {
            return new StaffingEffect(quality, LOW_CREW_PENALTY);
        }
        return new StaffingEffect(Quality.values()[Math.max(0, quality.ordinal() - 1)], 0);
    }

    /** Half the minimum crew gives one lower quality level, or -4 if already inexperienced. */
    public static int halfCrewPenalty(Quality quality) {
        return java.util.Objects.requireNonNull(quality) == Quality.INEXPERIENCED
                ? LOW_CREW_PENALTY : -1;
    }

    /** Mixed crew quality is the rounded-up average of the individual quality values. */
    public static Quality averageQuality(Quality... qualities) {
        if (qualities == null || qualities.length == 0) {
            throw new IllegalArgumentException("At least one quality is required");
        }
        double sum = 0;
        for (Quality quality : qualities) {
            sum += java.util.Objects.requireNonNull(quality).skill();
        }
        int average = (int) Math.ceil(sum / qualities.length);
        for (Quality quality : Quality.values()) {
            if (quality.skill() >= average) {
                return quality;
            }
        }
        return Quality.ELITE;
    }

    public static int minimumAutomatedCrew(int originalCrew, int technologyLevel) {
        if (originalCrew < 1 || technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Invalid crew or automation technology");
        }
        double[] fractions = {0.75, 0.5, 0.25, 0.1, 0.05};
        return (int) Math.ceil(originalCrew * fractions[technologyLevel - 4]);
    }

    public static int automatedCrew(int originalCrew, int automationHp, int technologyLevel) {
        int minimum = minimumAutomatedCrew(originalCrew, technologyLevel);
        if (automationHp < 0 || automationHp > originalCrew - minimum) {
            throw new IllegalArgumentException("Automation exceeds crew reduction limit");
        }
        return originalCrew - automationHp;
    }

    /** Automation replaces deckhands first, then navigators; other roles are unchanged. */
    public static Requirements automatedRequirements(ShipSize size, int automationHp, int technologyLevel) {
        Requirements original = minimum(size);
        automatedCrew(original.total(), automationHp, technologyLevel);
        if (automationHp > original.deckhands() + original.navigators()) {
            throw new IllegalArgumentException("Automation exceeds replaceable deckhands and navigators");
        }
        int removedDeckhands = Math.min(automationHp, original.deckhands());
        int removedNavigators = automationHp - removedDeckhands;
        return new Requirements(original.pilots(), original.navigators() - removedNavigators,
                original.deckhands() - removedDeckhands, original.engineers(), original.pursers());
    }

    private static void checkRoll(int roll) {
        if (roll < 1 || roll > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
    }
}
