package com.cybersicilian.exile_core.gear;

import com.cybersicilian.exile.rules.Ammo;
import com.cybersicilian.exile_core.skills.ExileSkills;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Dedicated ammo slots (exile-rules {@link Ammo}): worn slots that hold ammunition outside the bag. Launchers draw from
 * them after ammo held in a hand and before the bag (vanilla bows and crossbows, and Tinkers' launchers, which all go
 * through {@code getProjectile}); picked-up ammo tops up a slot already holding it ({@code mixin/AmmoPickupMixin}); the
 * slot count follows the growth perks.
 *
 * <p>Where the slots live is a {@link Store}: the pack's is Curios' {@code ammo} slot type ({@code compat/curios}).
 * With no store installed, nothing here does anything.
 */
public final class AmmoSlots {
    /** Where a player's ammo slots live. */
    public interface Store {
        /** The ammo slots' stacks in order, live: shrinking or growing one changes the slot. Either side. */
        List<ItemStack> stacks(Player player);

        /** Gives the player {@code slots} ammo slots. Server only; called once a second, so cheap when unchanged. */
        void resize(ServerPlayer player, int slots);
    }

    private static Store store;

    private AmmoSlots() {}

    /** Installs the store (once, from compat) and starts listening. */
    public static void install(Store s) {
        if (store != null) throw new IllegalStateException("ammo slot store already installed");
        store = s;
        NeoForge.EVENT_BUS.register(new AmmoSlots.Events());
    }

    public static boolean installed() { return store != null; }

    /** The ammo slots' stacks, or none without a store. */
    public static List<ItemStack> stacks(Player player) {
        return store == null ? List.of() : store.stacks(player);
    }

    /** The first ammo slot stack {@code accepts} takes, or empty. */
    public static ItemStack find(Player player, Predicate<ItemStack> accepts) {
        for (ItemStack s : stacks(player)) if (!s.isEmpty() && accepts.test(s)) return s;
        return ItemStack.EMPTY;
    }

    /**
     * Moves as much of {@code incoming} as fits into ammo slots already holding the same item; shrinks it by that much.
     * Returns how many moved. Server only: the slots sync from there.
     */
    public static int topUp(Player player, ItemStack incoming) {
        if (incoming.isEmpty() || player.level().isClientSide) return 0;
        int moved = 0;
        for (ItemStack held : stacks(player)) {
            if (incoming.isEmpty()) break;
            if (!ItemStack.isSameItemSameComponents(held, incoming)) continue;
            int n = Ammo.room(held.getCount(), held.getMaxStackSize(), incoming.getCount());
            held.grow(n);
            incoming.shrink(n);
            moved += n;
        }
        return moved;
    }

    /** Ammo slots this player should have, from their perks. */
    public static int slotsFor(ServerPlayer player) {
        return Ammo.slots(perk -> ExileSkills.has(player, perk));
    }

    static final class Events {
        @SubscribeEvent
        public void onProjectile(LivingGetProjectileEvent event) {
            if (!(event.getEntity() instanceof Player p)) return;
            ItemStack found = event.getProjectileItemStack();
            // Ammo held in a hand is a deliberate pick and wins; the bag (or creative's free arrow) comes after the slots.
            if (!found.isEmpty() && (found == p.getOffhandItem() || found == p.getMainHandItem())) return;
            ItemStack weapon = event.getProjectileWeaponItemStack();
            if (!(weapon.getItem() instanceof ProjectileWeaponItem launcher)) return;
            // The slots are a deliberate pick like a hand, so they take what a hand may hold (a crossbow's rockets too).
            ItemStack ammo = find(p, launcher.getSupportedHeldProjectiles(weapon).or(launcher.getAllSupportedProjectiles(weapon)));
            if (!ammo.isEmpty()) event.setProjectileItemStack(ammo);
        }

        @SubscribeEvent
        public void onTick(PlayerTickEvent.Post event) {
            if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 0) store.resize(p, slotsFor(p));
        }
    }
}
