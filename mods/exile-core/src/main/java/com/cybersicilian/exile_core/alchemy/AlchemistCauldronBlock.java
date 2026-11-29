package com.cybersicilian.exile_core.alchemy;

import com.cybersicilian.exile.rules.alchemy.BrewKind;
import com.cybersicilian.exile_core.ExileCore;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Alchemist's Cauldron (Alchemy tab, the rig): set over a fire, filled with a base, its liquid surface is the
 * brew map. Everything is done with things in hand: an ingredient (used, or dropped in), the paddle to stir, the
 * ladle, a salt, the bellows to heat, a vial or flask body to bottle, paper to write a recipe card, a recipe card to
 * repeat one. Sneak with an empty hand to tip it out.
 */
public class AlchemistCauldronBlock extends BaseEntityBlock {
    public static final MapCodec<AlchemistCauldronBlock> CODEC = simpleCodec(AlchemistCauldronBlock::new);
    /** Blocks that heat the cauldron from below (campfires must be lit). */
    public static final TagKey<Block> HEAT_SOURCES =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "alchemy_heat_sources"));
    private static final VoxelShape INSIDE = box(2, 4, 2, 14, 16, 14);
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), INSIDE, BooleanOp.ONLY_FIRST);

    public AlchemistCauldronBlock(Properties props) { super(props); }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AlchemistCauldronBlockEntity(pos, state); }

    public static boolean heated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (!below.is(HEAT_SOURCES)) return false;
        return !below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AlchemistCauldronBlockEntity be)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide()) {
            return be.view().liquid() || stack.is(Items.WATER_BUCKET)
                    ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ServerPlayer sp = (ServerPlayer) player;
        Component msg;

        if (!be.hasLiquid()) {
            AlchemyTables.MapEntry base = AlchemyTables.mapFilledBy(stack);
            if (base == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            be.fill(base, sp);
            if (!player.getAbilities().instabuild) {
                if (stack.getItem() instanceof BucketItem) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                else stack.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            player.displayClientMessage(Component.translatable("exile_core.alchemy.filled",
                    Component.translatable("exile_core.alchemy.map." + base.map().id())), true);
            return ItemInteractionResult.SUCCESS;
        }

        if (stack.is(AlchemyRegistry.PADDLE.get())) {
            msg = be.stir(sp);
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.3f, 1.6f);
        } else if (stack.is(AlchemyRegistry.LADLE.get())) {
            msg = be.ladle(sp);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 1f);
        } else if (stack.is(AlchemyRegistry.BELLOWS.get())) {
            msg = be.heat(sp);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.3f, 1.5f);
        } else if (stack.is(AlchemyRegistry.RECIPE_CARD.get()) && stack.has(AlchemyRegistry.CARD.get())) {
            msg = be.repeatCard(sp, stack.get(AlchemyRegistry.CARD.get()));
            if (msg == null) msg = Component.translatable("exile_core.alchemy.card_repeated");
        } else if (stack.is(Items.PAPER)) {
            ItemStack card = be.writeCard();
            if (card.isEmpty()) msg = Component.translatable("exile_core.alchemy.nothing_brewed");
            else {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                give(player, card);
                msg = Component.translatable("exile_core.alchemy.card_written");
            }
        } else if (stack.is(Items.GLASS_BOTTLE) || stack.is(AlchemyRegistry.FLASK_BODY.get())) {
            BrewKind kind = be.brewKind();
            boolean flaskBody = stack.is(AlchemyRegistry.FLASK_BODY.get());
            if (kind == null) msg = Component.translatable("exile_core.alchemy.nothing_brewed");
            else if ((kind == BrewKind.FLASK) != flaskBody) {
                msg = Component.translatable(kind == BrewKind.FLASK ? "exile_core.alchemy.needs_flask" : "exile_core.alchemy.needs_vial");
            } else {
                ItemStack out = be.bottle(sp);
                if (!out.isEmpty()) {
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                    msg = Component.translatable("exile_core.alchemy.bottled", out.getHoverName());
                    give(player, out);
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
                } else {
                    msg = null;
                }
            }
        } else {
            AlchemyTables.Salt salt = AlchemyTables.saltFor(stack);
            AlchemyTables.Ingredient ing = salt == null ? AlchemyTables.ingredientFor(stack) : null;
            if (salt == null && ing == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            msg = salt != null ? be.salt(sp, salt) : be.addIngredient(sp, ing, MortarItem.grind(stack));
            if (msg == null) {
                msg = added(stack, ing);
                if (!player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4f, 1.4f);
            }
        }
        if (msg != null) player.displayClientMessage(msg, true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AlchemistCauldronBlockEntity be)) return InteractionResult.PASS;
        if (level.isClientSide()) return be.view().liquid() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (!be.hasLiquid()) return InteractionResult.PASS;
        if (player.isShiftKeyDown()) {
            be.reset();
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 0.8f);
            player.displayClientMessage(Component.translatable("exile_core.alchemy.emptied"), true);
        } else {
            var c = be.cauldron();
            int effects = c == null ? 0 : c.landings().size();
            player.displayClientMessage(Component.translatable("exile_core.alchemy.status",
                    Component.translatable("exile_core.alchemy.map." + be.mapId()), effects,
                    heated(level, pos) ? Component.translatable("exile_core.alchemy.fire_lit") : Component.translatable("exile_core.alchemy.fire_out")), true);
        }
        return InteractionResult.SUCCESS;
    }

    /** Ingredients and salts dropped into the liquid go in one at a time, for the player who dropped them. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide() || !(entity instanceof ItemEntity item)) return;
        if (item.getY() > pos.getY() + 1.0 || item.getY() < pos.getY() + 0.2) return;
        if (!(item.getOwner() instanceof ServerPlayer player)) return;
        if (!(level.getBlockEntity(pos) instanceof AlchemistCauldronBlockEntity be) || !be.hasLiquid()) return;
        ItemStack stack = item.getItem();
        AlchemyTables.Salt salt = AlchemyTables.saltFor(stack);
        AlchemyTables.Ingredient ing = salt == null ? AlchemyTables.ingredientFor(stack) : null;
        if (salt == null && ing == null) return;
        if (!be.takeDrop(level.getGameTime())) return;
        Component msg = salt != null ? be.salt(player, salt) : be.addIngredient(player, ing, MortarItem.grind(stack));
        if (msg == null) {
            player.displayClientMessage(added(stack, ing), true);
            stack.shrink(1);
            item.setItem(stack);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4f, 1.4f);
        } else {
            player.displayClientMessage(msg, true);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof AlchemistCauldronBlockEntity be) || !be.view().liquid()) return;
        if (!heated(level, pos) || random.nextInt(3) != 0) return;
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        level.addParticle(be.view().sludge() ? ParticleTypes.SMOKE : ParticleTypes.BUBBLE_POP, x, pos.getY() + 0.9, z, 0, 0.02, 0);
    }

    /** What the action bar says when an ingredient or salt goes in: its name, and how fine it was ground. */
    private static Component added(ItemStack stack, AlchemyTables.Ingredient ing) {
        // an ingredient goes by its alchemical name (a dandelion is sunwort); a salt by its item name
        Component name = ing != null
                ? Component.translatable("exile_core.alchemy.ingredient." + ing.rules().id())
                : stack.getHoverName();
        float grind = MortarItem.grind(stack);
        return grind > 0
                ? Component.translatable("exile_core.alchemy.added_ground", name, Math.round(grind * 100))
                : Component.translatable("exile_core.alchemy.added", name);
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
