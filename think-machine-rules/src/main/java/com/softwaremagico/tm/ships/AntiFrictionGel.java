package com.softwaremagico.tm.ships;

/** Defensive bonuses of the anti-friction hull coating (manual p. 9). */
public enum AntiFrictionGel {
    PHYSICAL(2), ENERGY(1);

    private final int defenseDice;

    AntiFrictionGel(int defenseDice) {
        this.defenseDice = defenseDice;
    }

    public int defenseDice() {
        return defenseDice;
    }

    public static final int DURATION_WEEKS = 2;
}
