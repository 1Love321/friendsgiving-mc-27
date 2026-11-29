package com.cybersicilian.exile_core.inventory;

import static com.cybersicilian.exile_core.inventory.InventoryLayout.*;

import com.cybersicilian.exile.rules.CraftGrid;
import com.cybersicilian.exile_core.crafting.StationAssignments;
import com.cybersicilian.exile_core.skills.ExileSkills;
import com.cybersicilian.exile_core.storage.InventoryLock;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * The player's inventory as the pack has it: every slot you can carry, at once (design bible: Inventory). Your own
 * 3x3 grid, armour, offhand, your own three rows and the hotbar, the worn pack's rows (up to 36 more, {@link
 * PackRows}), and the accessory column ({@link AccessorySlots}). Slots the player doesn't have yet are still laid out
 * and the screen draws them blocked: grid cells past your ring, own rows not open yet ({@link InventoryLock}) and pack
 * slots past the worn pack are inactive; blocked accessory places have no slot. Opened in place of vanilla's inventory ({@link ExileInventory#open}); vanilla's menu stays the player's own.
 */
public final class ExileInventoryMenu extends AbstractContainerMenu {
    public static final int RESULT = 0, CRAFT = 1, ARMOR = 10, OFFHAND = 14, OWN = 15, HOTBAR = 42, PACK = 51;
    public static final int ACCESSORIES = PACK + PackRows.MAX;
    /** The perk grant that grows your own grid (skills table, Construction's carpentry). */
    public static final String HAND_GRANT = "hand_grid.ring";
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation[] WORN_ICONS = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

    private final Player player;
    private final CraftingContainer craft = new TransientCraftingContainer(this, CRAFT_SIZE, CRAFT_SIZE);
    private final ResultContainer result = new ResultContainer();
    private final List<AccessorySlots.Place> column;
    /** Open pack slots and your own grid's ring: computed on the server, synced to the client's screen. */
    private final DataSlot packSize = DataSlot.standalone(), handRing = DataSlot.standalone();

    /** The server's menu, with the column it sent to the client. */
    public ExileInventoryMenu(int id, Inventory inv, List<AccessorySlots.Place> column) {
        super(ExileInventory.MENU.get(), id);
        this.player = inv.player;
        this.column = List.copyOf(column);
        IItemHandlerModifiable pack = player.level().isClientSide ? new ItemStackHandler(PackRows.MAX) : new WornPack(player);
        addSlot(new ResultSlot(player, craft, result, 0, RESULT_X, RESULT_Y));
        for (int r = 0; r < CRAFT_SIZE; r++) {
            for (int c = 0; c < CRAFT_SIZE; c++) addSlot(new HandCell(r, c));
        }
        for (int k = 0; k < WORN.length; k++) addSlot(new Worn(inv, 39 - k, ARMOR_X, ARMOR_Y + k * SLOT, WORN[k], WORN_ICONS[k]));
        addSlot(new Worn(inv, 40, OFFHAND_X, OFFHAND_Y, EquipmentSlot.OFFHAND, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD));
        for (int i = 9; i < 36; i++) addSlot(new OwnSlot(inv, i));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, LEFT + c * SLOT, HOTBAR_Y));
        for (int i = 0; i < PackRows.MAX; i++) addSlot(new PackSlot(pack, i));
        for (int n = 0; n < this.column.size(); n++) {
            Slot slot = AccessorySlots.slot(player, this.column.get(n), columnX(n), columnY(n));
            if (slot != null) addSlot(slot);
        }
        addDataSlot(packSize);
        addDataSlot(handRing);
        handRing.set(CraftGrid.HAND_START);
        measure();
    }

    /** The client's menu, built from what the server sent. */
    public ExileInventoryMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, AccessorySlots.Place.LIST.decode(buf));
    }

    /** The accessory column, open and blocked places, top to bottom. */
    public List<AccessorySlots.Place> column() { return column; }

    /** Pack slots open now (the rest of the four rows show blocked). */
    public int packSize() { return packSize.get(); }

    /** Your own grid's ring: the top-left {@code ring x ring} cells are yours, the rest show blocked. */
    public int handRing() { return handRing.get(); }

    /** The server's counts: the worn pack's slots and your own grid's ring from Construction's perks. */
    private void measure() {
        if (!(player instanceof ServerPlayer sp)) return;
        packSize.set(PackRows.size(sp));
        handRing.set(CraftGrid.handRing(ExileSkills.granted(sp, HAND_GRANT)));
    }

    @Override
    public void broadcastChanges() {
        measure();
        super.broadcastChanges();
    }

    @Override
    public void slotsChanged(net.minecraft.world.Container container) {
        if (container == craft) craftResult();
    }

    /** Your own grid's result, by the same rule as vanilla's grids ({@link StationAssignments#forOwnGrid}). */
    private void craftResult() {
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
        setRemoteSlot(RESULT, out);
        sp.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), RESULT, out));
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        result.clearContent();
        if (!p.level().isClientSide) clearContainer(p, craft);
    }

    @Override
    public boolean stillValid(Player p) { return true; }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != result && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index == RESULT) {
            stack.getItem().onCraftedBy(stack, p.level(), p);
            if (!move(stack, true, HOTBAR, PACK, OWN, HOTBAR, PACK, ACCESSORIES)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, before);
        } else if (index < OWN || index >= ACCESSORIES) {
            if (!move(stack, false, OWN, HOTBAR, HOTBAR, PACK, PACK, ACCESSORIES)) return ItemStack.EMPTY;
        } else if (!equip(stack)) {
            boolean moved = index < HOTBAR ? move(stack, false, PACK, ACCESSORIES, HOTBAR, PACK)
                    : index < PACK ? move(stack, false, OWN, HOTBAR, PACK, ACCESSORIES)
                    : move(stack, false, OWN, HOTBAR, HOTBAR, PACK);
            if (!moved) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, stack);
        if (index == RESULT) p.drop(stack, false);
        return before;
    }

    /** Shift-click from your rows puts armour on, then an accessory in its slot (a backpack on the back). */
    private boolean equip(ItemStack stack) {
        EquipmentSlot es = player.getEquipmentSlotForItem(stack);
        if (es.isArmor()) {
            int target = ARMOR + 3 - es.getIndex();
            if (!slots.get(target).hasItem() && moveItemStackTo(stack, target, target + 1, false)) return true;
        }
        return slots.size() > ACCESSORIES && moveItemStackTo(stack, ACCESSORIES, slots.size(), false);
    }

    /** Moves into each [from, to) range in turn until the stack is gone; true when anything moved. */
    private boolean move(ItemStack stack, boolean reverse, int... ranges) {
        boolean moved = false;
        for (int i = 0; i + 1 < ranges.length && !stack.isEmpty(); i += 2) {
            moved |= moveItemStackTo(stack, ranges[i], ranges[i + 1], reverse);
        }
        return moved;
    }

    /** A cell of your own grid: usable inside its ring. */
    private final class HandCell extends Slot {
        private final int ring;

        HandCell(int r, int c) {
            super(craft, r * CRAFT_SIZE + c, CRAFT_X + c * SLOT, CRAFT_Y + r * SLOT);
            this.ring = CraftGrid.ringOf(r, c);
        }

        @Override
        public boolean isActive() { return ring <= handRing.get(); }

        @Override
        public boolean mayPlace(ItemStack stack) { return isActive(); }
    }

    /** One of your own main slots: shown always, usable once its row is open (Tailoring's pockets). */
    private static final class OwnSlot extends Slot {
        OwnSlot(Inventory inv, int i) { super(inv, i, LEFT + (i % 9) * SLOT, ownY(i)); }

        @Override
        public boolean isActive() { return !InventoryLock.isLocked(((Inventory) container).player, getContainerSlot()); }

        @Override
        public boolean mayPlace(ItemStack stack) { return isActive() && super.mayPlace(stack); }
    }

    /** Armour and the offhand: what vanilla's armour slots refuse, and a pack, which goes on the back. */
    private static final class Worn extends Slot {
        private final EquipmentSlot equipment;
        private final ResourceLocation icon;

        Worn(Inventory inv, int index, int x, int y, EquipmentSlot equipment, ResourceLocation icon) {
            super(inv, index, x, y);
            this.equipment = equipment;
            this.icon = icon;
        }

        private Player owner() { return ((Inventory) container).player; }

        @Override
        public int getMaxStackSize() { return equipment.isArmor() ? 1 : super.getMaxStackSize(); }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (!equipment.isArmor()) return true;
            return stack.canEquip(equipment, owner()) && !PackRows.wornOnBack(stack);
        }

        @Override
        public boolean mayPickup(Player p) {
            ItemStack worn = getItem();
            if (equipment.isArmor() && !worn.isEmpty() && !p.isCreative()
                    && EnchantmentHelper.has(worn, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) return false;
            return super.mayPickup(p);
        }

        @Override
        public void setByPlayer(ItemStack now, ItemStack was) {
            owner().onEquipItem(equipment, was, now);
            super.setByPlayer(now, was);
        }

        @Override
        public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() { return Pair.of(InventoryMenu.BLOCK_ATLAS, icon); }
    }

    /** One of the pack's slots: usable while the worn pack has that many; a pack can't go in a pack. */
    private final class PackSlot extends SlotItemHandler {
        PackSlot(IItemHandlerModifiable pack, int i) { super(pack, i, packX(i), packY(i)); }

        @Override
        public boolean isActive() { return getSlotIndex() < packSize.get(); }

        @Override
        public boolean mayPlace(ItemStack stack) { return isActive() && !PackRows.wornOnBack(stack) && super.mayPlace(stack); }

        @Override
        public boolean mayPickup(Player p) { return isActive() && super.mayPickup(p); }

        /** Vanilla grows and shrinks the stack a slot returns, then calls this: hand the result to the pack. */
        @Override
        public void setChanged() { ((IItemHandlerModifiable) getItemHandler()).setStackInSlot(getSlotIndex(), getItem()); }
    }
}
