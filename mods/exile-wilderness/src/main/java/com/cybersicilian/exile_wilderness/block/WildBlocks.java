package com.cybersicilian.exile_wilderness.block;

import com.cybersicilian.exile_wilderness.ExileWilderness;
import java.util.function.Supplier;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The redwood set. Spruce's sounds and block set type stand in until redwood has its own. */
public final class WildBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExileWilderness.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExileWilderness.MODID);

    private static BlockBehaviour.Properties copy(Block b) {
        return BlockBehaviour.Properties.ofFullCopy(b);
    }

    public static final DeferredBlock<StrippableLogBlock> STRIPPED_REDWOOD_LOG = block("stripped_redwood_log",
            () -> new StrippableLogBlock(copy(Blocks.STRIPPED_SPRUCE_LOG), null));
    public static final DeferredBlock<StrippableLogBlock> REDWOOD_LOG = block("redwood_log",
            () -> new StrippableLogBlock(copy(Blocks.SPRUCE_LOG), STRIPPED_REDWOOD_LOG));
    public static final DeferredBlock<StrippableLogBlock> STRIPPED_REDWOOD_WOOD = block("stripped_redwood_wood",
            () -> new StrippableLogBlock(copy(Blocks.STRIPPED_SPRUCE_WOOD), null));
    public static final DeferredBlock<StrippableLogBlock> REDWOOD_WOOD = block("redwood_wood",
            () -> new StrippableLogBlock(copy(Blocks.SPRUCE_WOOD), STRIPPED_REDWOOD_WOOD));
    /** The dense core of an elder redwood: a reward for felling one (a Tinkers material later). */
    public static final DeferredBlock<StrippableLogBlock> REDWOOD_HEARTWOOD = block("redwood_heartwood",
            () -> new StrippableLogBlock(copy(Blocks.STRIPPED_DARK_OAK_LOG).strength(4.0F), null));
    public static final DeferredBlock<Block> REDWOOD_PLANKS = block("redwood_planks",
            () -> new Block(copy(Blocks.SPRUCE_PLANKS)));
    public static final DeferredBlock<StairBlock> REDWOOD_STAIRS = block("redwood_stairs",
            () -> new StairBlock(REDWOOD_PLANKS.get().defaultBlockState(), copy(Blocks.SPRUCE_STAIRS)));
    public static final DeferredBlock<SlabBlock> REDWOOD_SLAB = block("redwood_slab",
            () -> new SlabBlock(copy(Blocks.SPRUCE_SLAB)));
    public static final DeferredBlock<FenceBlock> REDWOOD_FENCE = block("redwood_fence",
            () -> new FenceBlock(copy(Blocks.SPRUCE_FENCE)));
    public static final DeferredBlock<FenceGateBlock> REDWOOD_FENCE_GATE = block("redwood_fence_gate",
            () -> new FenceGateBlock(WoodType.SPRUCE, copy(Blocks.SPRUCE_FENCE_GATE)));
    public static final DeferredBlock<DoorBlock> REDWOOD_DOOR = BLOCKS.register("redwood_door",
            () -> new DoorBlock(BlockSetType.SPRUCE, copy(Blocks.SPRUCE_DOOR)));
    public static final DeferredItem<DoubleHighBlockItem> REDWOOD_DOOR_ITEM = ITEMS.register("redwood_door",
            () -> new DoubleHighBlockItem(REDWOOD_DOOR.get(), new Item.Properties()));
    public static final DeferredBlock<TrapDoorBlock> REDWOOD_TRAPDOOR = block("redwood_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.SPRUCE, copy(Blocks.SPRUCE_TRAPDOOR)));
    public static final DeferredBlock<LeavesBlock> REDWOOD_LEAVES = block("redwood_leaves",
            () -> new LeavesBlock(copy(Blocks.SPRUCE_LEAVES)));
    public static final DeferredBlock<RedwoodSaplingBlock> REDWOOD_SAPLING = block("redwood_sapling",
            () -> new RedwoodSaplingBlock(copy(Blocks.SPRUCE_SAPLING)));

    private static <B extends Block> DeferredBlock<B> block(String name, Supplier<B> factory) {
        DeferredBlock<B> b = BLOCKS.register(name, factory);
        ITEMS.registerSimpleBlockItem(b);
        return b;
    }

    private WildBlocks() {
    }
}
