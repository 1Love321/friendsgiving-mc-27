package com.cybersicilian.exile.rules.alchemy;

/**
 * A point or step on the cauldron map (Alchemy tab, the cauldron map). North is +y (restorative), east is +x
 * (stimulant). The map centre is the origin.
 */
public record Vec2(double x, double y) {
    public static final Vec2 ZERO = new Vec2(0, 0);

    public Vec2 plus(Vec2 o) { return new Vec2(x + o.x, y + o.y); }

    public Vec2 minus(Vec2 o) { return new Vec2(x - o.x, y - o.y); }

    public Vec2 scale(double k) { return new Vec2(x * k, y * k); }

    public double length() { return Math.hypot(x, y); }

    public double distance(Vec2 o) { return Math.hypot(x - o.x, y - o.y); }

    public double dot(Vec2 o) { return x * o.x + y * o.y; }

    public Vec2 lerp(Vec2 to, double t) { return new Vec2(x + (to.x - x) * t, y + (to.y - y) * t); }

    /** Turns this point clockwise around the centre by {@code degrees} (seen from above, north up). */
    public Vec2 rotate(double degrees) {
        double r = Math.toRadians(degrees);
        double c = Math.cos(r), s = Math.sin(r);
        return new Vec2(x * c + y * s, -x * s + y * c);
    }

    /** Compass bearing from the centre, clockwise from north, in [0, 360). */
    public double bearing() {
        double b = Math.toDegrees(Math.atan2(x, y));
        return b < 0 ? b + 360 : b;
    }

    /** True when both coordinates are within {@code eps} of the other point's. */
    public boolean near(Vec2 o, double eps) { return Math.abs(x - o.x) <= eps && Math.abs(y - o.y) <= eps; }
}
