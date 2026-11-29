package com.cybersicilian.exile_core.compat.curios;

import com.cybersicilian.exile.rules.Ammo;
import com.cybersicilian.exile_core.gear.AmmoSlots;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** The bodies of {@link AmmoSlotGameTest}; loaded only with Curios. */
final class AmmoSlotChecks {
    private static final GameProfile ARCHER =
            new GameProfile(UUID.fromString("a3307000-0000-4000-8000-0000000a3307"), "ammo_slot_test");

    private AmmoSlotChecks() {}

    // a FakePlayer, not makeMockServerPlayerInLevel: the mock's connection rejects NeoForge's attachment sync
    private static ServerPlayer archer(GameTestHelper helper) {
        ServerPlayer p = FakePlayerFactory.get(helper.getLevel(), ARCHER);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        p.getInventory().clearContent();
        resize(p, Ammo.BASE);
        handler(p).getStacks().setStackInSlot(0, ItemStack.EMPTY);
        return p;
    }

    private static ICurioStacksHandler handler(ServerPlayer p) {
        return CuriosApi.getCuriosInventory(p).flatMap(inv -> inv.getStacksHandler(Ammo.SLOT))
                .orElseThrow(() -> new IllegalStateException("players have no '" + Ammo.SLOT + "' Curios slot"));
    }

    /** Resizes as the once-a-second tick would, then lets Curios apply it (it does so on the entity's own tick). */
    private static void resize(ServerPlayer p, int slots) {
        new CuriosAmmo().resize(p, slots);
        handler(p).update();
    }

    private static void ammo(ServerPlayer p, ItemStack stack) {
        handler(p).getStacks().setStackInSlot(0, stack);
    }

    static void slotsGrowFromOneToThree(GameTestHelper helper) {
        ServerPlayer p = archer(helper);
        if (AmmoSlots.stacks(p).size() != 1) {
            helper.fail("A new player has " + AmmoSlots.stacks(p).size() + " ammo slots, expected 1");
            return;
        }
        resize(p, 3);
        if (AmmoSlots.stacks(p).size() != 3) {
            helper.fail("Both growth perks gave " + AmmoSlots.stacks(p).size() + " ammo slots, expected 3");
            return;
        }
        resize(p, 9);
        if (AmmoSlots.stacks(p).size() != Ammo.MAX) {
            helper.fail("Asking for 9 gave " + AmmoSlots.stacks(p).size() + " ammo slots, expected the cap " + Ammo.MAX);
            return;
        }
        resize(p, 1);
        if (AmmoSlots.stacks(p).size() != 1) {
            helper.fail("Losing the perks left " + AmmoSlots.stacks(p).size() + " ammo slots, expected 1");
            return;
        }
        helper.succeed();
    }

    static void bowDrawsFromTheAmmoSlotBeforeTheBag(GameTestHelper helper) {
        ServerPlayer p = archer(helper);
        ItemStack bow = new ItemStack(Items.BOW);
        p.getInventory().setItem(1, new ItemStack(Items.SPECTRAL_ARROW, 10));   // hotbar: always open
        ammo(p, new ItemStack(Items.ARROW, 5));
        if (!p.getProjectile(bow).is(Items.ARROW)) {
            helper.fail("The bow drew " + p.getProjectile(bow) + ", not the ammo slot's arrows");
            return;
        }
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TIPPED_ARROW, 2));
        if (!p.getProjectile(bow).is(Items.TIPPED_ARROW)) {
            helper.fail("With arrows in the off hand the bow drew " + p.getProjectile(bow));
            return;
        }
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        ammo(p, new ItemStack(Items.FIREWORK_ROCKET, 3));        // a bow can't shoot rockets: the bag's arrows instead
        if (!p.getProjectile(bow).is(Items.SPECTRAL_ARROW)) {
            helper.fail("With rockets in the ammo slot the bow drew " + p.getProjectile(bow));
            return;
        }
        if (!p.getProjectile(new ItemStack(Items.CROSSBOW)).is(Items.FIREWORK_ROCKET)) {
            helper.fail("The crossbow drew " + p.getProjectile(new ItemStack(Items.CROSSBOW)) + ", not the slot's rockets");
            return;
        }
        helper.succeed();
    }

    static void pickupsTopUpTheAmmoSlot(GameTestHelper helper) {
        ServerPlayer p = archer(helper);
        ammo(p, new ItemStack(Items.ARROW, 5));
        p.getInventory().add(new ItemStack(Items.ARROW, 3));
        if (AmmoSlots.stacks(p).get(0).getCount() != 8 || p.getInventory().countItem(Items.ARROW) != 0) {
            helper.fail("Picking up 3 arrows left the slot at " + AmmoSlots.stacks(p).get(0)
                    + " and " + p.getInventory().countItem(Items.ARROW) + " in the bag");
            return;
        }
        p.getInventory().add(new ItemStack(Items.SPECTRAL_ARROW, 4));
        if (p.getInventory().countItem(Items.SPECTRAL_ARROW) != 4) {
            helper.fail("Other ammo went somewhere other than the bag");
            return;
        }
        ammo(p, new ItemStack(Items.ARROW, 63));
        boolean took = p.getInventory().add(new ItemStack(Items.ARROW, 3));
        if (!took || AmmoSlots.stacks(p).get(0).getCount() != 64 || p.getInventory().countItem(Items.ARROW) != 2) {
            helper.fail("3 arrows into a slot of 63 left " + AmmoSlots.stacks(p).get(0) + " and "
                    + p.getInventory().countItem(Items.ARROW) + " in the bag (add returned " + took + ")");
            return;
        }
        ammo(p, ItemStack.EMPTY);
        p.getInventory().add(new ItemStack(Items.ARROW, 3));
        if (!AmmoSlots.stacks(p).get(0).isEmpty()) {
            helper.fail("An empty ammo slot filled itself with " + AmmoSlots.stacks(p).get(0));
            return;
        }
        helper.succeed();
    }
}
