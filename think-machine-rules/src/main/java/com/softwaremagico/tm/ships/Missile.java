package com.softwaremagico.tm.ships;

/** Ammunition carried in missile systems; bombs normally require an atmosphere. */
public enum Missile {
    SPARROW(5, 250, 7, 4, 1, false),
    COMET(5, 250, 9, 2, 1, false),
    EAGLE(5, 300, 11, 0, 1, false),
    SWARM(5, 400, 5, 4, 4, false),
    ATMOSPHERIC_BOMB(4, 150, 14, -4, 1, true),
    CLUSTER_BOMB(4, 150, 10, -2, 1, true),
    PLASMA_BOMB(6, 300, 20, -4, 1, true);

    public enum Skill { GUNNERY, AFI }

    private final int technology, price, damage, difficulty, hits;
    private final boolean bomb;
    Missile(int technology, int price, int damage, int difficulty, int hits, boolean bomb) {
        this.technology = technology;
        this.price = price;
        this.damage = damage;
        this.difficulty = difficulty;
        this.hits = hits;
        this.bomb = bomb;
    }

    public int technologyLevel() { return technology; }
    public int damageDice() { return damage; }
    public int hits() { return hits; }
    public boolean bomb() { return bomb; }
    public Skill firingSkill() { return bomb ? Skill.AFI : Skill.GUNNERY; }

    /** In vacuum a bomb needs an external push from a tractor beam. */
    public boolean canLaunch(boolean atmosphere, boolean tractorAssisted) {
        return !bomb || atmosphere || tractorAssisted;
    }

    public int price(boolean sensorGuided) {
        validateGuidance(sensorGuided);
        return price * (sensorGuided ? 2 : 1);
    }

    public int difficultyModifier(boolean sensorGuided, boolean weaponLocked) {
        validateGuidance(sensorGuided);
        return difficulty + (sensorGuided && weaponLocked ? 1 : 0);
    }

    private void validateGuidance(boolean sensorGuided) {
        if (bomb && sensorGuided) {
            throw new IllegalArgumentException("The guided upgrade is specified for missiles, not bombs");
        }
    }
}
