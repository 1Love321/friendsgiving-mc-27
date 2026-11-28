package com.cybersicilian.exile_commons.world;

import com.cybersicilian.exile_commons.economy.Coins;
import com.cybersicilian.exile_commons.registry.CommonsRegistries;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A coin. A full stack of 100 turns into one coin of the next kind on its own. Sneak-use inside a town to
 * deposit the stack into your account there, which pays your Outpost Deeds' upkeep.
 */
public class CoinItem extends Item {
    public final Coins.Kind kind;

    public CoinItem(Coins.Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || kind == Coins.Kind.PLATINUM || !(entity instanceof Player player)) {
            return;
        }
        if (stack.getCount() >= 100) {
            stack.shrink(100);
            ItemStack up = new ItemStack(CommonsRegistries.coin(Coins.Kind.values()[kind.ordinal() + 1]));
            if (!player.getInventory().add(up)) {
                player.drop(up, false);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            SettlementData data = SettlementData.get(server.getServer());
            Optional<SettlementData.Town> town = data.townAt(server, player.blockPosition());
            if (town.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.exile_commons.no_town_here"), true);
                return InteractionResultHolder.fail(stack);
            }
            long value = kind.value * stack.getCount();
            data.deposit(town.get(), player.getUUID(), value);
            stack.setCount(0);
            player.displayClientMessage(Component.translatable("message.exile_commons.deposited",
                    Coins.format(value), town.get().settlement.name,
                    Coins.format(data.balance(town.get(), player.getUUID()))), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
