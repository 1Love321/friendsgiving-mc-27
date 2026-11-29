package com.cybersicilian.exile_core.inventory;

import com.cybersicilian.exile.rules.CraftGrid;
import com.cybersicilian.exile_core.crafting.StationAssignments;
import com.cybersicilian.exile_core.skills.ExileSkills;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Your own crafting grid, for whichever menu hosts the inventory: 3x3 at most ({@link CraftGrid#HAND_MAX}), its
 * top-left {@code ring x ring} cells usable, the ring grown by Construction's carpentry perks ({@link #GRANT}). It
 * makes what vanilla's grids make, by the same station rule ({@link StationAssignments#forOwnGrid}). The host adds
 * {@link #ring()} as a data slot, calls {@link #measure()} on the server, {@link #update} from {@code slotsChanged}
 * and {@link #removed} when it closes.
 */
public final class HandGrid {
    public static final int SIZE = 3;
    /** The perk grant that grows your own grid (skills table, Construction's carpentry). */
    public static final String GRANT = "hand_grid.ring";

    private final AbstractContainerMenu menu;
    private final Player player;
    private final CraftingContainer craft;
    private final ResultContainer result = new ResultContainer();
    private final DataSlot ring = DataSlot.standalone();

    public HandGrid(AbstractContainerMenu menu, Player player) {
        this.menu = menu;
        this.player = player;
        this.craft = new TransientCraftingContainer(menu, SIZE, SIZE);
        ring.set(CraftGrid.HAND_START);
    }

    /** The ring, computed on the server and synced to the client's screen. */
    public DataSlot ring() { return ring; }

    public void measure() {
        if (player instanceof ServerPlayer sp) ring.set(CraftGrid.handRing(ExileSkills.granted(sp, GRANT)));
    }

    public ResultSlot resultSlot(int x, int y) {
        return new ResultSlot(player, craft, result, 0, x, y);
    }

    /** Cell (r, c), usable inside the ring and while {@code shut} is false. */
    public Slot cell(int r, int c, int x, int y, BooleanSupplier shut) {
        int cellRing = CraftGrid.ringOf(r, c);
        return new Slot(craft, r * SIZE + c, x, y) {
            @Override
            public boolean isActive() { return cellRing <= ring.get(); }

            @Override
            public boolean mayPlace(ItemStack stack) { return isActive() && !shut.getAsBoolean(); }
        };
    }

    public boolean owns(Container container) { return container == craft; }

    public boolean isResult(Slot slot) { return slot.container == result; }

    /** Recomputes the result and sends it to the client, the result being the host's slot {@code resultIndex}. */
    public void update(int resultIndex) {
        if (!(player.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer sp)) return;
        CraftingInput input = craft.asCraftInput();
        Optional<RecipeHolder<CraftingRecipe>> found = StationAssignments.INSTANCE.forOwnGrid(
                level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level), level, input);
        ItemStack out = ItemStack.EMPTY;
        if (found.isPresent() && result.setRecipeUsed(level, sp, found.get())) {
            ItemStack made = found.get().value().assemble(input, level.registryAccess());
            if (made.isItemEnabled(level.enabledFeatures())) out = made;
        }
        result.setItem(0, out);
        menu.setRemoteSlot(resultIndex, out);
        sp.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, menu.incrementStateId(), resultIndex, out));
    }

    /** The menu closed: the grid's things go back to you, or fall if you're gone (vanilla's clearContainer). */
    public void removed(Player p) {
        result.clearContent();
        if (p.level().isClientSide) return;
        boolean gone = !p.isAlive() || p instanceof ServerPlayer sp && sp.hasDisconnected();
        for (int i = 0; i < craft.getContainerSize(); i++) {
            ItemStack stack = craft.removeItemNoUpdate(i);
            if (stack.isEmpty()) continue;
            if (gone) p.drop(stack, false);
            else p.getInventory().placeItemBackInInventory(stack);
        }
    }
}
