package com.softwaremagico.tm.ships;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Loaded rounds in a missile system. The rotary system can select any loaded round. */
public record MissileMagazine(Weapon launcher, boolean expanded, List<Missile> rounds) {
    public record Launch(Missile round, MissileMagazine remaining) { }

    public MissileMagazine {
        switch (Objects.requireNonNull(launcher)) {
            case SINGLE_MISSILE_SYSTEM, MULTIPLE_MISSILE_SYSTEM, ROTARY_MISSILE_SYSTEM -> { }
            default -> throw new IllegalArgumentException("Not a missile system");
        }
        rounds = List.copyOf(rounds);
        if (rounds.size() > launcher.ammunitionCapacity(expanded)) {
            throw new IllegalArgumentException("Missile system capacity exceeded");
        }
    }

    /** Non-rotary systems fire the next loaded round. */
    public Launch launch(int selectedRound, boolean atmosphere, boolean tractorAssisted) {
        if (selectedRound < 0 || selectedRound >= rounds.size()
                || (selectedRound != 0 && launcher != Weapon.ROTARY_MISSILE_SYSTEM)) {
            throw new IllegalArgumentException("Cannot select this round");
        }
        Missile round = rounds.get(selectedRound);
        if (!round.canLaunch(atmosphere, tractorAssisted)) {
            throw new IllegalStateException("A bomb cannot be launched in vacuum without a tractor beam");
        }
        List<Missile> remaining = new ArrayList<>(rounds);
        remaining.remove(selectedRound);
        return new Launch(round, new MissileMagazine(launcher, expanded, remaining));
    }
}
