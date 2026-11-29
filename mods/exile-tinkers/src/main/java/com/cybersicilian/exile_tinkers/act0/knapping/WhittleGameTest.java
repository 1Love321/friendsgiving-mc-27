package com.cybersicilian.exile_tinkers.act0.knapping;

import com.cybersicilian.exile.rules.forging.ForgeQuality;
import com.cybersicilian.exile.rules.knapping.KnapGrid;
import com.cybersicilian.exile_tinkers.ExileTinkers;
import com.cybersicilian.exile_tinkers.act0.Act0;
import com.cybersicilian.exile_tinkers.forge.Craft;
import com.cybersicilian.exile_tinkers.forge.Forge;
import com.cybersicilian.exile_tinkers.forge.Forged;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Whittling, headless: a stick cut from the ends of the grain inward comes out a Superior wooden handle; one cut
 * against the grain first tears, and comes out Fine.
 */
@GameTestHolder(ExileTinkers.MODID)
@PrefixGameTestTemplate(false)
public final class WhittleGameTest {
    private static final ResourceLocation STICK = ExileTinkers.id("stones/stick");

    private WhittleGameTest() {
    }

    @GameTest(template = "empty")
    public static void withTheGrainIsSuperior(GameTestHelper helper) {
        check(helper, false, ForgeQuality.SUPERIOR);
    }

    @GameTest(template = "empty")
    public static void againstTheGrainTears(GameTestHelper helper) {
        check(helper, true, ForgeQuality.FINE);
    }

    private static void check(GameTestHelper helper, boolean tearFirst, ForgeQuality expected) {
        ServerPlayer carver = FakePlayerFactory.getMinecraft(helper.getLevel());
        carver.getInventory().clearContent();
        KnapTable.Stone stick = KnapTable.stone(STICK).orElse(null);
        if (stick == null || stick.medium() != Medium.WOOD) {
            helper.fail("no wood row " + STICK);
            return;
        }
        BlockPos at = new BlockPos(1, 2, 1);
        helper.setBlock(at.below(), Blocks.STONE.defaultBlockState());
        helper.setBlock(at, Act0.KNAP_SURFACE.get().defaultBlockState());
        KnapSurfaceBlockEntity surface = (KnapSurfaceBlockEntity) helper.getBlockEntity(at);
        surface.lay(new ItemStack(Items.STICK), stick);
        if (tearFirst) {
            surface.strike(carver, 3, 0);   // wood on both sides: tears (4, 0) off too, outside the handle
        }
        // The handle keeps rows 3 and 4; cut every other row from its west end eastward.
        for (int y = 0; y < KnapGrid.SIZE; y++) {
            if (y == 3 || y == 4) {
                continue;
            }
            for (int x = 0; x < KnapGrid.SIZE; x++) {
                surface.strike(carver, x, y);
            }
        }
        for (ItemStack stack : carver.getInventory().items) {
            if (stack.is(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tconstruct:tool_handle")))) {
                Forged stamp = stack.get(Forge.FORGED.get());
                if (stamp == null || stamp.quality() != expected || stamp.craft() != Craft.WHITTLED) {
                    helper.fail("expected a " + expected + " whittled handle, got " + stamp);
                    return;
                }
                helper.succeed();
                return;
            }
        }
        helper.fail("no handle came off the stick");
    }
}
