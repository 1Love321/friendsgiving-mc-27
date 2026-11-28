package com.cybersicilian.exile.rules;

public record Pos(int x, int y, int z) {
    public Pos offset(int dx, int dy, int dz) { return new Pos(x + dx, y + dy, z + dz); }
}
