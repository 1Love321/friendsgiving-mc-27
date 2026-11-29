package com.cybersicilian.exile_core.food.campfire;

import com.cybersicilian.exile.rules.CampRules;
import com.cybersicilian.exile_core.data.ExileXp;
import com.cybersicilian.exile_core.food.Cooking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * The bow drill (Design tab, By hand: lighting a fire is a verb). Campfires are placed cold. Hold use on one and
 * draw the bow for a couple of seconds: smoke curls from the hearth, and at the end the tinder catches or it doesn't.
 * The chance grows with Cooking (the campfire is the first kitchen); damp air halves it, and rain on an open fire
 * makes it hopeless. Each draw spends a few calories and wears the cord.
 */
public final class BowDrillItem extends Item {
    /** One full draw, in ticks. */
    public static final int DRAW_TICKS = 50;
    /** Calories one draw spends. */
    public static final double DRAW_CALORIES = 5.0;

    public BowDrillItem(Properties props) { super(props); }

    static boolean lightable(BlockState state) {
        return state.is(BlockTags.CAMPFIRES) && CampfireBlock.canLight(state);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !lightable(ctx.getLevel().getBlockState(ctx.getClickedPos()))) return InteractionResult.PASS;
        player.startUsingItem(ctx.getHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return DRAW_TICKS; }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(entity instanceof Player player)) return;
        BlockPos pos = target(level, player);
        if (pos == null) {
            player.releaseUsingItem();
            return;
        }
        if (level.isClientSide()) {
            if (remaining % 4 == 0) {
                double strength = 1.0 - remaining / (double) DRAW_TICKS;
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3,
                        pos.getY() + 0.3, pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3, 0, 0.02 + 0.03 * strength, 0);
            }
        } else if (remaining % 10 == 0) {
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.4f, 1.6f + level.random.nextFloat() * 0.2f);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) return stack;
        BlockPos pos = target(level, player);
        if (pos == null) return stack;
        if (!player.isCreative()) {
            if (ExileXp.of(player).calories().empty()) {
                player.displayClientMessage(Component.translatable("exile_core.bow_drill.too_tired"), true);
                return stack;
            }
            ExileXp.of(player).calories().drain(DRAW_CALORIES);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        }
        boolean wet = level.isRaining() && level.getBiome(pos).value().hasPrecipitation();
        boolean open = level.canSeeSky(pos.above());
        double chance = player.isCreative() ? 1.0 : CampRules.bowDrillChance(Cooking.baseLevel(player), wet, open);
        if (player.getRandom().nextDouble() < chance) {
            BlockState state = level.getBlockState(pos);
            level.setBlock(pos, state.setValue(CampfireBlock.LIT, true), Block.UPDATE_ALL_IMMEDIATE);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.6f, 1.2f);
            player.displayClientMessage(Component.translatable("exile_core.bow_drill.lit"), true);
        } else {
            player.displayClientMessage(Component.translatable(wet && open
                    ? "exile_core.bow_drill.too_wet" : "exile_core.bow_drill.failed"), true);
        }
        return stack;
    }

    /** The cold campfire the player is drilling, or null when they looked away. */
    private static BlockPos target(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return null;
        return lightable(level.getBlockState(hit.getBlockPos())) ? hit.getBlockPos() : null;
    }
}
