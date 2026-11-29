package com.cybersicilian.exile_commons.world;

import com.cybersicilian.exile_commons.economy.Coins;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A town hall fixture, not a separate portable Ledger. */
public final class TownLedgerBlock extends Block {
    public TownLedgerBlock(Properties properties) { super(properties); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            SettlementData.get(serverLevel.getServer()).townAt(serverLevel, pos).ifPresentOrElse(town -> {
                var s = town.settlement;
                player.displayClientMessage(Component.translatable("command.exile_commons.info.head", s.name,
                        s.tier.name().toLowerCase(java.util.Locale.ROOT), s.population(), Math.round(s.averageMood()),
                        Coins.format(s.market.treasury()), s.freeBedrooms), false);
            }, () -> player.displayClientMessage(Component.translatable("message.exile_commons.no_town_here"), true));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
