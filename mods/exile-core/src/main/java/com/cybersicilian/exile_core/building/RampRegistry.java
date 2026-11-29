package com.cybersicilian.exile_core.building;

import com.cybersicilian.exile_core.ExileCore;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Ramps, one per row of {@code /exile_core/ramps.json} (Ian, 29 Nov 2026: "ramps like in Eco that are smooth for
 * vehicles"). Each {@code <id>_ramp} copies its base block's strength, sound, colour, tool rule and flammability. The
 * same table drives {@code tools/ramps/gen_ramps.py}, which writes the assets and data, so a new row is one line here
 * and one generator run. ExileCore calls {@link #init} once.
 */
public final class RampRegistry {
    private RampRegistry() {}

    /** One table row: the ramp's id stem and the vanilla (or any registered) block it is made from. */
    public record RampMaterial(String id, ResourceLocation base) {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ExileCore.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ExileCore.MODID);

    public static final List<RampMaterial> MATERIALS = readTable();
    /** {@code <id>_ramp} blocks by material id, in table order. */
    public static final Map<String, DeferredBlock<RampBlock>> RAMPS;
    public static final Map<String, DeferredItem<BlockItem>> RAMP_ITEMS;

    static {
        Map<String, DeferredBlock<RampBlock>> ramps = new LinkedHashMap<>();
        Map<String, DeferredItem<BlockItem>> items = new LinkedHashMap<>();
        for (RampMaterial material : MATERIALS) {
            DeferredBlock<RampBlock> ramp = BLOCKS.register(material.id() + "_ramp", () -> new RampBlock(propertiesOf(material.base())));
            ramps.put(material.id(), ramp);
            items.put(material.id(), ITEMS.registerSimpleBlockItem(ramp));
        }
        RAMPS = Collections.unmodifiableMap(ramps);
        RAMP_ITEMS = Collections.unmodifiableMap(items);
    }

    public static void init(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) RAMP_ITEMS.values().forEach(e::accept);
        });
        // Wood ramps catch and spread fire like planks (vanilla's own odds for planks and stairs).
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> RAMPS.values().forEach(ramp -> {
            if (ramp.get().defaultBlockState().ignitedByLava()) ((FireBlock) Blocks.FIRE).setFlammable(ramp.get(), 5, 20);
        })));
    }

    /** The base block's feel, without its loot table or shape. Runs during block registration, after vanilla's. */
    private static BlockBehaviour.Properties propertiesOf(ResourceLocation baseId) {
        Block base = BuiltInRegistries.BLOCK.get(baseId);
        BlockState state = base.defaultBlockState();
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(base.defaultMapColor())
                .strength(base.defaultDestroyTime(), base.getExplosionResistance())
                .sound(state.getSoundType())
                .instrument(state.instrument());
        if (state.requiresCorrectToolForDrops()) props = props.requiresCorrectToolForDrops();
        if (state.ignitedByLava()) props = props.ignitedByLava();
        return props;
    }

    private static List<RampMaterial> readTable() {
        String path = "/" + ExileCore.MODID + "/ramps.json";
        try (InputStream in = RampRegistry.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing ramp table " + path);
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            List<RampMaterial> rows = new ArrayList<>();
            for (JsonElement row : root.getAsJsonArray("ramps")) {
                JsonObject o = row.getAsJsonObject();
                rows.add(new RampMaterial(o.get("id").getAsString(), ResourceLocation.parse(o.get("base").getAsString())));
            }
            return List.copyOf(rows);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read ramp table " + path, e);
        }
    }
}
