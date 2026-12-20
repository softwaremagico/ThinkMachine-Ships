package com.softwaremagico.tm.ships;

/** Base values from the ship statistics and HP tables. */
public enum ShipSize {
    SHUTTLE(1, 1, 0, 6, 1, 0, 12, 20000, 0, 10, 12, 15, 18, 24),
    FREIGHTER(2, 2, 4, 10, 20, -2, 10, 80000, 0, 24, 30, 35, 45, 60),
    TRANSPORT(4, 20, 20, 15, 50, -4, 8, 500000, 1, 80, 100, 120, 150, 200),
    HEAVY_FREIGHTER(6, 50, 50, 25, 100, -6, 6, 1000000, 2, 150, 180, 210, 270, 360),
    LINER(8, 150, 150, 40, 300, -8, 4, 6000000, 3, 240, 300, 360, 450, 600),
    TITAN(12, 500, 500, 100, 800, -10, 2, 12000000, 4, 800, 1000, 1200, 1500, 2000);

    final int damageModifier;
    final int crew;
    final int passengers;
    final int vitality;
    final int cargo;
    final int maneuver;
    final int speedPercent;
    final int price;
    final int hitModifier;
    private final int[] hp;

    ShipSize(int damageModifier, int crew, int passengers, int vitality, int cargo, int maneuver,
             int speedPercent, int price, int hitModifier, int... hp) {
        this.damageModifier = damageModifier;
        this.crew = crew;
        this.passengers = passengers;
        this.vitality = vitality;
        this.cargo = cargo;
        this.maneuver = maneuver;
        this.speedPercent = speedPercent;
        this.price = price;
        this.hitModifier = hitModifier;
        this.hp = hp;
    }

    public int hpAt(int technologyLevel) {
        if (technologyLevel < 4 || technologyLevel > 8) {
            throw new IllegalArgumentException("Technology level must be between 4 and 8");
        }
        return hp[technologyLevel - 4];
    }

    public int damageModifier() {
        return damageModifier;
    }
}
