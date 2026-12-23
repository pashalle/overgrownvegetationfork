package com.yayuy.overgrownvegetation.data;

/** Tuning for legacy repellent lamps and spore alarms; independent of FrontRaids. */
public final class DefenseTable {
    public static final DefenseTable DEFAULT = new DefenseTable(null);

    public static final class Json {
        public RepellentLamp repellentLamp;
        public SporeAlarm sporeAlarm;
        public GunTurret gunTurret;
    }
    public static final class RepellentLamp {
        public Double radius;
        public Double velophyllDetectRange;
        public Double coverRadius;
    }
    public static final class SporeAlarm {
        public Double radius;
        public Double phaseWarnFraction;
    }
    public static final class GunTurret {
        public Double damage, roundsPerMinute, range, velophyllRange;
        public Double minElevation, maxElevation, traverseSpeed, elevationSpeed, aimTolerance;
        public Integer retargetIntervalTicks, clusterBomblets;
        public Double clusterBombletSize, corruptRadius, mortarDisableChance, bombDisableChance;
        public Double shielderDetectRange, modelScale, tracerSpeed;
    }

    private final double lampRadius;
    private final double velophyllDetectRange;
    private final double lampCoverRadius;
    private final double alarmRadius;
    private final double alarmPhaseWarnFraction;
    private final double turretDamage, turretRoundsPerMinute, turretRange, turretVelophyllRange;
    private final double turretMinElevation, turretMaxElevation, turretTraverseSpeed, turretElevationSpeed;
    private final double turretAimTolerance, turretClusterBombletSize, turretCorruptRadius;
    private final double turretMortarDisableChance, turretBombDisableChance, turretShielderDetectRange;
    private final double turretModelScale, turretTracerSpeed;
    private final int turretRetargetIntervalTicks, turretClusterBomblets;

    private DefenseTable(Json json) {
        RepellentLamp lamp = json != null && json.repellentLamp != null ? json.repellentLamp : new RepellentLamp();
        SporeAlarm alarm = json != null && json.sporeAlarm != null ? json.sporeAlarm : new SporeAlarm();
        lampRadius = lamp.radius != null ? Math.max(1.0D, lamp.radius) : 12.0D;
        velophyllDetectRange = lamp.velophyllDetectRange != null ? Math.max(0.0D, lamp.velophyllDetectRange) : 64.0D;
        lampCoverRadius = lamp.coverRadius != null ? Math.max(0.0D, lamp.coverRadius) : 4.0D;
        alarmRadius = alarm.radius != null ? Math.max(1.0D, alarm.radius) : 96.0D;
        alarmPhaseWarnFraction = alarm.phaseWarnFraction != null
                ? Math.max(0.0D, Math.min(1.0D, alarm.phaseWarnFraction)) : 0.9D;

        GunTurret turret = json != null && json.gunTurret != null ? json.gunTurret : new GunTurret();
        turretDamage = turret.damage != null ? Math.max(0.0D, turret.damage) : 15.0D;
        turretRoundsPerMinute = turret.roundsPerMinute != null ? Math.max(1.0D, turret.roundsPerMinute) : 240.0D;
        turretRange = turret.range != null ? Math.max(1.0D, turret.range) : 48.0D;
        turretVelophyllRange = turret.velophyllRange != null ? Math.max(1.0D, turret.velophyllRange) : 64.0D;
        turretMinElevation = turret.minElevation != null ? Math.max(-90.0D, Math.min(90.0D, turret.minElevation)) : -28.0D;
        turretMaxElevation = turret.maxElevation != null ? Math.max(-90.0D, Math.min(90.0D, turret.maxElevation)) : 85.0D;
        turretTraverseSpeed = turret.traverseSpeed != null ? Math.max(0.01D, turret.traverseSpeed) : 1.125D;
        turretElevationSpeed = turret.elevationSpeed != null ? Math.max(0.01D, turret.elevationSpeed) : 4.0D;
        turretAimTolerance = turret.aimTolerance != null ? Math.max(0.1D, turret.aimTolerance) : 3.0D;
        turretRetargetIntervalTicks = turret.retargetIntervalTicks != null ? Math.max(1, turret.retargetIntervalTicks) : 10;
        turretClusterBomblets = turret.clusterBomblets != null ? Math.max(0, turret.clusterBomblets) : 3;
        turretClusterBombletSize = turret.clusterBombletSize != null ? Math.max(0.05D, Math.min(1.0D, turret.clusterBombletSize)) : 0.45D;
        turretCorruptRadius = turret.corruptRadius != null ? Math.max(0.0D, turret.corruptRadius) : 4.0D;
        turretMortarDisableChance = turret.mortarDisableChance != null ? Math.max(0.0D, Math.min(1.0D, turret.mortarDisableChance)) : 0.15D;
        turretBombDisableChance = turret.bombDisableChance != null ? Math.max(0.0D, Math.min(1.0D, turret.bombDisableChance)) : 1.0D;
        turretShielderDetectRange = turret.shielderDetectRange != null ? Math.max(0.0D, turret.shielderDetectRange) : 40.0D;
        turretModelScale = turret.modelScale != null ? Math.max(0.1D, Math.min(4.0D, turret.modelScale)) : 1.5D;
        turretTracerSpeed = turret.tracerSpeed != null ? Math.max(0.5D, turret.tracerSpeed) : 3.0D;
    }
    public static DefenseTable fromJson(Json json) { return json == null ? DEFAULT : new DefenseTable(json); }
    public double lampRadius() { return lampRadius; }
    public double velophyllDetectRange() { return velophyllDetectRange; }
    public double lampCoverRadius() { return lampCoverRadius; }
    public double alarmRadius() { return alarmRadius; }
    public double alarmPhaseWarnFraction() { return alarmPhaseWarnFraction; }
    public double turretDamage() { return turretDamage; }
    public int turretFireIntervalTicks() { return Math.max(1, (int)Math.round(1200.0D/turretRoundsPerMinute)); }
    public double turretRange() { return turretRange; }
    public double turretVelophyllRange() { return turretVelophyllRange; }
    public double turretMinElevation() { return turretMinElevation; }
    public double turretMaxElevation() { return turretMaxElevation; }
    public double turretTraverseSpeed() { return turretTraverseSpeed; }
    public double turretElevationSpeed() { return turretElevationSpeed; }
    public double turretAimTolerance() { return turretAimTolerance; }
    public int turretRetargetIntervalTicks() { return turretRetargetIntervalTicks; }
    public int turretClusterBomblets() { return turretClusterBomblets; }
    public double turretClusterBombletSize() { return turretClusterBombletSize; }
    public double turretCorruptRadius() { return turretCorruptRadius; }
    public double turretMortarDisableChance() { return turretMortarDisableChance; }
    public double turretBombDisableChance() { return turretBombDisableChance; }
    public double turretShielderDetectRange() { return turretShielderDetectRange; }
    public double turretModelScale() { return turretModelScale; }
    public double turretTracerSpeed() { return turretTracerSpeed; }
}
