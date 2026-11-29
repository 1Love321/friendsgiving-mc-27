package com.cybersicilian.exile_core.ui.client;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/**
 * Which screens are the player's own inventory: vanilla's, and any screen that stands in for it (Exile's inventory, a
 * worn backpack's). What belongs on the inventory (the Ledger's ribbon, the nearby-storage sheet, the hand grid's
 * inlay) asks here, so it follows whichever view is open. A view may keep a strip right of its panel for its own
 * controls ({@link #right}), so what pins beside it starts past that; may reach above its {@code getGuiTop} (a worn
 * backpack's body band), so what pins to its top asks {@link #top}; and says how far left of an accessory slot its
 * frame starts ({@link #accessoryFrame}), so what rides beside a slot (its show/hide eye) sits just outside.
 */
public final class InventoryViews {
    private record View(Predicate<Screen> test, int rightInset, int accessoryFrame, int topInset) {}

    private static final List<View> VIEWS = new CopyOnWriteArrayList<>(List.of(new View(s -> s instanceof InventoryScreen, 0, 0, 0)));

    private InventoryViews() {}

    /** Adds a screen that stands in for the inventory. Client side; call it during client setup. */
    public static void register(Predicate<Screen> view) { register(view, 0, 0, 0); }

    /**
     * The same, with {@code rightInset} pixels right of the panel taken by the view's own controls, its accessory
     * slots' frame starting {@code accessoryFrame} pixels left of each slot, and {@code topInset} pixels of the view
     * above its {@code getGuiTop}.
     */
    public static void register(Predicate<Screen> view, int rightInset, int accessoryFrame, int topInset) {
        VIEWS.add(new View(view, rightInset, accessoryFrame, topInset));
    }

    /** The screen as an inventory view, or null when it isn't one. */
    public static AbstractContainerScreen<?> of(Screen screen) {
        return view(screen) == null ? null : (AbstractContainerScreen<?>) screen;
    }

    /** Where the view and its own controls end on the right, in screen pixels. */
    public static int right(AbstractContainerScreen<?> s) {
        View v = view(s);
        return s.getGuiLeft() + s.getXSize() + (v == null ? 0 : v.rightInset());
    }

    /** Where the view's panel starts at the top, in screen pixels. */
    public static int top(AbstractContainerScreen<?> s) {
        View v = view(s);
        return s.getGuiTop() - (v == null ? 0 : v.topInset());
    }

    /** How far left of an accessory slot the view's frame around it starts. */
    public static int accessoryFrame(AbstractContainerScreen<?> s) {
        View v = view(s);
        return v == null ? 0 : v.accessoryFrame();
    }

    private static View view(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?>)) return null;
        for (View v : VIEWS) if (v.test().test(screen)) return v;
        return null;
    }
}
