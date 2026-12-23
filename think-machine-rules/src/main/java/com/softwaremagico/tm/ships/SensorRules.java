package com.softwaremagico.tm.ships;

import java.util.Objects;

/** Sensor scan limits and detection levels; roll resolution is left to the caller. */
public final class SensorRules {
    public enum Information { GENERAL_CHARACTERISTICS, IDENTITY, ACTIVE_SYSTEMS, SYSTEM_DETAILS, COMPLETE }

    private SensorRules() { }

    /** One point is subtracted for each astronomical unit of distance. */
    public static int rollModifier(EquipmentCatalog.Sensor sensor, double distanceAu) {
        if (!Double.isFinite(distanceAu) || distanceAu < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return rollModifier(sensor) - (int) Math.floor(distanceAu);
    }

    /** Combined sensor modifier from distance, enemy ECM and any additional modifiers. */
    public static int rollModifier(EquipmentCatalog.Sensor sensor, double distanceAu, int ecmLevel,
                                   int additionalModifier) {
        if (ecmLevel < 0) {
            throw new IllegalArgumentException("Invalid ECM level");
        }
        return rollModifier(sensor, distanceAu) - ecmLevel + additionalModifier;
    }

    public static int rollModifier(EquipmentCatalog.Sensor sensor) {
        return switch (Objects.requireNonNull(sensor)) {
            case RADAR -> -2;
            case LASER_RADAR -> -1;
            case DENSITOMETER -> 0;
            case INFRARED -> 1;
            case EMS -> 2;
            case NEUTRINO -> 3;
            case PSYCHIC -> throw new IllegalArgumentException("Psychic sensor modifier is not specified");
        };
    }

    public static int maxDetectionLevel(EquipmentCatalog.Sensor sensor, boolean weaponLock) {
        return switch (Objects.requireNonNull(sensor)) {
            case RADAR -> weaponLock ? 3 : 1;
            case LASER_RADAR -> weaponLock ? 3 : 2;
            case DENSITOMETER -> 3;
            case INFRARED -> 4;
            case EMS, NEUTRINO -> 5;
            case PSYCHIC -> throw new IllegalArgumentException("Psychic sensor detection level is not specified");
        };
    }

    /** Psychic sensors need a supporting sensor and only scan people, not ships or debris. */
    public static boolean canPsychicScan(int level, double distanceAu, boolean person, boolean supportSensor) {
        EquipmentCatalog.Sensor.PSYCHIC.atLevel(level);
        if (!Double.isFinite(distanceAu) || distanceAu < 0) {
            throw new IllegalArgumentException("Invalid distance");
        }
        return person && supportSensor && distanceAu <= level;
    }

    /** Empty when the scan fails or the sensor cannot detect the target. */
    public static java.util.Optional<Information> information(EquipmentCatalog.Sensor sensor, int successes,
                                                               boolean successful, double distanceAu, int sensorLevel) {
        if (!Double.isFinite(distanceAu) || distanceAu < 0 || sensorLevel < 1) {
            throw new IllegalArgumentException("Invalid range or sensor level");
        }
        sensor.atLevel(sensorLevel);
        if (!successful || distanceAu > sensorLevel) {
            return java.util.Optional.empty();
        }
        int level = Math.min(Math.max(0, successes), maxDetectionLevel(sensor, false));
        return java.util.Optional.of(switch (level) {
            case 0, 1 -> Information.GENERAL_CHARACTERISTICS;
            case 2 -> Information.IDENTITY;
            case 3 -> Information.ACTIVE_SYSTEMS;
            case 4 -> Information.SYSTEM_DETAILS;
            default -> Information.COMPLETE;
        });
    }

    public static boolean canTraceSublight(int successes, int turnsElapsed) {
        return turnsElapsed >= 0 && turnsElapsed <= 4 && successes >= 10;
    }

    public static boolean canTraceJump(int successes, int turnsElapsed, boolean portalUsedSince) {
        return turnsElapsed >= 0 && turnsElapsed <= 5 && !portalUsedSince && successes >= 15;
    }

    public static int weaponLockBonus(boolean selfPropelled) {
        return selfPropelled ? 2 : 1;
    }

    /**
     * Cloaking field modifier: radar, laser radar and infrared rely on light; densitometers,
     * EMS and neutrino sensors detect gravitational and other anomalies (manual pp. 18-20).
     */
    public static int cloakingModifier(EquipmentCatalog.Sensor sensor, CloakingField field, int level) {
        Objects.requireNonNull(field).requireLevel(level);
        return usesLight(Objects.requireNonNull(sensor))
                ? field.lightSensorModifier(level)
                : field.otherSensorModifier(level);
    }

    /** Hull signature treatment modifier, using the same light/other sensor distinction. */
    public static int stealthHullModifier(EquipmentCatalog.Sensor sensor, StealthHull treatment, int level) {
        Objects.requireNonNull(treatment);
        return usesLight(Objects.requireNonNull(sensor))
                ? treatment.lightSensorModifier(level)
                : treatment.otherSensorModifier(level);
    }

    /** Full detection modifier: sensor type, distance, enemy ECM, stealth and other modifiers. */
    public static int detectionModifier(EquipmentCatalog.Sensor sensor, double distanceAu, int ecmLevel,
                                        CloakingField field, int fieldLevel, StealthHull treatment,
                                        int treatmentLevel, int additionalModifier) {
        int modifier = rollModifier(Objects.requireNonNull(sensor), distanceAu, ecmLevel, additionalModifier);
        if (field != null) {
            modifier += cloakingModifier(sensor, field, fieldLevel);
        }
        if (treatment != null) {
            modifier += stealthHullModifier(sensor, treatment, treatmentLevel);
        }
        return modifier;
    }

    private static boolean usesLight(EquipmentCatalog.Sensor sensor) {
        return switch (sensor) {
            case RADAR, LASER_RADAR, INFRARED -> true;
            case DENSITOMETER, EMS, NEUTRINO -> false;
            case PSYCHIC -> throw new IllegalArgumentException("Psychic sensor modifier is not specified");
        };
    }

    /** Silent movement imposes -4 on every sensor roll and lasts at most 24 hours without life support. */
    public static int silentMovementModifier() {
        return -4;
    }

    public static final int SILENT_MOVEMENT_HOURS = 24;

    public static boolean canAct(boolean silentMovement) {
        return !silentMovement;
    }

    /** Hull type and visible weapons can be recognized at range 1 without a sensor roll. */
    public static boolean visualIdentification(double distanceAu) {
        return Double.isFinite(distanceAu) && distanceAu >= 0 && distanceAu <= 1;
    }

    /** Identifying the individual ship requires four successes on the jump-route lore roll. */
    public static boolean identifiesIndividualShip(double distance, int successes) {
        if (successes < 0) {
            throw new IllegalArgumentException("Successes cannot be negative");
        }
        return visualIdentification(distance) && successes >= 4;
    }

    /** A ship approaching to visual range undetected can make one surprise attack round. */
    public static boolean surpriseAttack(boolean detected, double distanceAu) {
        return !detected && visualIdentification(distanceAu);
    }

    /** Interplanetary transmission range in DTJ after ECM interference. */
    public static double communicationRange(EquipmentCatalog.Sensor sensor, int sensorLevel, int ecmLevel) {
        Objects.requireNonNull(sensor).atLevel(sensorLevel);
        if (sensor == EquipmentCatalog.Sensor.RADAR || sensor == EquipmentCatalog.Sensor.PSYCHIC || ecmLevel < 0) {
            throw new IllegalArgumentException("Invalid sensor or ECM level");
        }
        return Math.max(0, sensorLevel / 2.0 - ecmLevel);
    }

    public static double proximityDistance(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("Roll must be a d20 result");
        }
        return d20 / 2.0;
    }

    /** A failed proximity-alert scan may be repeated once the other ship closes to half the distance. */
    public static double proximityRetrialDistance(double initialDistanceAu) {
        if (!Double.isFinite(initialDistanceAu) || initialDistanceAu < 0) {
            throw new IllegalArgumentException("Invalid distance");
        }
        return initialDistanceAu / 2.0;
    }

    /** A weapon lock requires at least scan level 2. */
    public static int weaponLockLevel(int scanLevel, int defenderVictoryPoints) {
        if (scanLevel < 2 || defenderVictoryPoints < 0) {
            throw new IllegalArgumentException("Weapon lock requires scan level 2 or more");
        }
        return Math.max(0, scanLevel - defenderVictoryPoints);
    }

    /**
     * Establishes a lock using the sensor's lock-specific information limit.
     * The defender may reduce an established lock without breaking it until it reaches zero.
     */
    public static int acquireWeaponLock(EquipmentCatalog.Sensor sensor, int sensorLevel, double distanceAu,
                                        int scanSuccesses, int defenderVictoryPoints) {
        Objects.requireNonNull(sensor).atLevel(sensorLevel);
        if (!Double.isFinite(distanceAu) || distanceAu < 0 || scanSuccesses < 0 || defenderVictoryPoints < 0) {
            throw new IllegalArgumentException("Invalid weapon lock scan");
        }
        int scanLevel = Math.min(maxDetectionLevel(sensor, true), scanSuccesses);
        return distanceAu > sensorLevel || scanLevel < 2 ? 0 : weaponLockLevel(scanLevel, defenderVictoryPoints);
    }

    /** After a failed proximity scan, retries are at half the original range and then at visual range. */
    public static boolean canRetryProximityScan(double initialDistance, double distance, int failedScans) {
        double halfDistance = proximityRetrialDistance(initialDistance);
        if (!Double.isFinite(distance) || distance < 0 || failedScans < 1) {
            throw new IllegalArgumentException("Invalid proximity scan retry");
        }
        return switch (failedScans) {
            case 1 -> distance <= halfDistance || visualIdentification(distance);
            case 2 -> visualIdentification(distance);
            default -> false;
        };
    }

    /** Only one tactical scan per target per battle, even if the scan failed. */
    public static boolean canTacticalScan(java.util.Set<String> scannedTargets, String target) {
        java.util.Objects.requireNonNull(scannedTargets);
        return scannedTargets.add(java.util.Objects.requireNonNull(target));
    }

    /** Registers an attempt, including a failed roll, against both per-battle limits. */
    public static boolean tryTacticalScan(java.util.Map<String, String> attempts, String scanner, String target,
                                          boolean battleOpening) {
        Objects.requireNonNull(attempts);
        Objects.requireNonNull(scanner);
        Objects.requireNonNull(target);
        if (!battleOpening || attempts.containsKey(scanner) || attempts.containsValue(target)) {
            return false;
        }
        attempts.put(scanner, target);
        return true;
    }

    /** Convoys at sublight speed can use slow Morse pulses instead of normal messages. */
    public static boolean canUseMorse(boolean sublight, boolean sameConvoy) {
        return sublight && sameConvoy;
    }

    /** Audio, video and data require an active sensor system and are disrupted at sublight. */
    public static boolean canTransmit(boolean activeSensors, boolean sublight) {
        return activeSensors && !sublight;
    }

    public static int tacticalDamageBonus(int successes) {
        if (successes < 0) {
            throw new IllegalArgumentException("Successes cannot be negative");
        }
        return successes;
    }

    /** The tactical scan bonus applies only to the first combat turn. */
    public static int tacticalDamageBonus(int successes, int combatTurn) {
        if (combatTurn < 1) {
            throw new IllegalArgumentException("Combat turns start at one");
        }
        int bonus = tacticalDamageBonus(successes);
        return combatTurn == 1 ? bonus : 0;
    }
}
