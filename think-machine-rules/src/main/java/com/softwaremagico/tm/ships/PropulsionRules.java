package com.softwaremagico.tm.ships;

/** Operational limits of auxiliary propulsion systems. */
public final class PropulsionRules {
    public static final int JET_FREE_TURNS = 3;
    public static final int AFTERBURNER_DURATION_TURNS = 6;

    /** One charge gives six rounds of +2 maneuverability unless a piloting fumble disables the engines. */
    public record AfterburnerState(int charges, int roundsRemaining, boolean enginesDisabled) {
        public AfterburnerState {
            if (charges < 0 || roundsRemaining < 0 || roundsRemaining > AFTERBURNER_DURATION_TURNS
                    || (enginesDisabled && roundsRemaining != 0)) {
                throw new IllegalArgumentException("Invalid afterburner state");
            }
        }

        public AfterburnerState ignite() {
            if (charges == 0 || roundsRemaining > 0 || enginesDisabled) {
                throw new IllegalStateException("Afterburner cannot ignite");
            }
            return new AfterburnerState(charges - 1, AFTERBURNER_DURATION_TURNS, false);
        }

        public int maneuverBonus() {
            return roundsRemaining > 0 ? 2 : 0;
        }

        public AfterburnerState endRound(boolean pilotingFumble) {
            if (roundsRemaining == 0) {
                return this;
            }
            return new AfterburnerState(charges, pilotingFumble ? 0 : roundsRemaining - 1, pilotingFumble);
        }
    }

    /** A jet activation is continuous and cannot be restarted within the same scene. */
    public record JetState(int turnsUsed, boolean firing, boolean damaged) {
        public JetState {
            if (turnsUsed < 0 || (firing && (turnsUsed == 0 || damaged))) {
                throw new IllegalArgumentException("Invalid propulsion jet state");
            }
        }

        public JetState fire(boolean atmosphere, Integer d20) {
            if (damaged || (!firing && turnsUsed > 0)) {
                throw new IllegalStateException("Jets are damaged or already used this scene");
            }
            int turn = Math.incrementExact(turnsUsed);
            boolean working = jetsSurvive(turn, atmosphere, d20);
            return new JetState(turn, working, !working);
        }

        public JetState stop() {
            return new JetState(turnsUsed, false, damaged);
        }

        /** Damage persists between scenes until repaired. */
        public JetState nextScene() {
            return new JetState(0, false, damaged);
        }

        public int infraredDetectionBonus() {
            return firing ? 1 : 0;
        }

        public int incomingMissileHitBonus() {
            return firing ? 1 : 0;
        }
    }

    private PropulsionRules() { }

    public static int afterburnerUses(boolean doubled) {
        return afterburnerUses(doubled, 0);
    }

    /** Each purchased refill provides another ten uses. */
    public static int afterburnerUses(boolean doubled, int refills) {
        if (refills < 0) {
            throw new IllegalArgumentException("Refills cannot be negative");
        }
        return (doubled ? 20 : 10) + 10 * refills;
    }

    /** In an atmosphere the jets are destroyed; otherwise a roll is needed after three turns. */
    public static boolean jetsSurvive(int turn, boolean atmosphere, Integer d20) {
        if (turn < 1) {
            throw new IllegalArgumentException("Invalid turn");
        }
        if (atmosphere) {
            return false;
        }
        if (turn <= JET_FREE_TURNS) {
            return true;
        }
        if (d20 == null || d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("A d20 roll is required after turn three");
        }
        return d20 <= 13;
    }

    public static boolean afterburnerDisablesEngines(boolean pilotingFumble) {
        return pilotingFumble;
    }
}
