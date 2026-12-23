package com.yayuy.overgrownvegetation.siege;

import net.minecraft.world.phys.Vec3;

/** Shared direction helpers used by the legacy automated turret. */
public final class CannonBallistics {
    private CannonBallistics() {}
    public static Vec3 direction(double elevationDeg,double azimuthDeg) {
        double el=Math.toRadians(elevationDeg),az=Math.toRadians(azimuthDeg),c=Math.cos(el);
        return new Vec3(Math.sin(az)*c,Math.sin(el),-Math.cos(az)*c);
    }
    public static double azimuthOf(double dx,double dz) { return normalizeAzimuth(Math.toDegrees(Math.atan2(dx,-dz))); }
    public static double elevationOf(Vec3 d) { return Math.toDegrees(Math.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z))); }
    public static double normalizeAzimuth(double d) { double v=d%360.0D; return v<0?v+360.0D:v; }
    public static double azimuthDelta(double a,double b) { double d=(b-a)%360.0D;if(d<=-180)d+=360;if(d>180)d-=360;return d; }
}
