package com.yayuy.overgrownvegetation.data;

/** Tuning for legacy repellent lamps and spore alarms; independent of FrontRaids. */
public final class DefenseTable {
    public static final DefenseTable DEFAULT = new DefenseTable(null);

    public static final class Json {
        public RepellentLamp repellentLamp;
        public SporeAlarm sporeAlarm;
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

    private final double lampRadius;
    private final double velophyllDetectRange;
    private final double lampCoverRadius;
    private final double alarmRadius;
    private final double alarmPhaseWarnFraction;

    private DefenseTable(Json json) {
        RepellentLamp lamp = json != null && json.repellentLamp != null ? json.repellentLamp : new RepellentLamp();
        SporeAlarm alarm = json != null && json.sporeAlarm != null ? json.sporeAlarm : new SporeAlarm();
        lampRadius = lamp.radius != null ? Math.max(1.0D, lamp.radius) : 12.0D;
        velophyllDetectRange = lamp.velophyllDetectRange != null ? Math.max(0.0D, lamp.velophyllDetectRange) : 64.0D;
        lampCoverRadius = lamp.coverRadius != null ? Math.max(0.0D, lamp.coverRadius) : 4.0D;
        alarmRadius = alarm.radius != null ? Math.max(1.0D, alarm.radius) : 96.0D;
        alarmPhaseWarnFraction = alarm.phaseWarnFraction != null
                ? Math.max(0.0D, Math.min(1.0D, alarm.phaseWarnFraction)) : 0.9D;
    }
    public static DefenseTable fromJson(Json json) { return json == null ? DEFAULT : new DefenseTable(json); }
    public double lampRadius() { return lampRadius; }
    public double velophyllDetectRange() { return velophyllDetectRange; }
    public double lampCoverRadius() { return lampCoverRadius; }
    public double alarmRadius() { return alarmRadius; }
    public double alarmPhaseWarnFraction() { return alarmPhaseWarnFraction; }
}
