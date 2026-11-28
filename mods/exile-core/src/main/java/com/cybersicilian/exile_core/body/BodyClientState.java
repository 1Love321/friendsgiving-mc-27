package com.cybersicilian.exile_core.body;

/** The last body state the server sent this client, read by the HUD (Design tab: The UI kit, HUD). Plain data. */
public final class BodyClientState {
    private static volatile BodySync current = BodySync.EMPTY;

    private BodyClientState() {}

    public static BodySync get() { return current; }

    static void set(BodySync sync) { current = sync; }
}
