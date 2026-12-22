package com.softwaremagico.tm.ships;

/** Conventional torpedo attack modes (manual p. 17). */
public final class TorpedoRules {
    public record Attack(int toHitModifier, int selfDamage, boolean shootdownPossible,
                         boolean usableInAtmosphere) { }

    private TorpedoRules() { }

    public static final int SHOOTDOWN_PENALTY = -6;
    public static final int ARMOR = 2;
    public static final int VITALITY = 3;

    /** Standard launch: can be shot down with -6, armor 2 and vitality 3. */
    public static Attack standard() {
        return new Attack(0, 0, true, false);
    }

    /** Point-blank launch: +2 to hit but the firing ship takes 8 damage. */
    public static Attack pointBlank() {
        return new Attack(2, 8, false, false);
    }
}
