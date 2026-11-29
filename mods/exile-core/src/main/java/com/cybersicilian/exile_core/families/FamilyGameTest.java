package com.cybersicilian.exile_core.families;

import com.cybersicilian.exile_core.ExileCore;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ExileCore.MODID)
@PrefixGameTestTemplate(false)
public final class FamilyGameTest {
    private FamilyGameTest() {}

    @GameTest(template = "empty")
    public static void everyVariantHasItsMembersAndTags(GameTestHelper helper) {
        var gaps = FamilyTable.INSTANCE.gaps();
        var todo = FamilyTable.INSTANCE.unlisted();
        if (!todo.isEmpty()) ExileCore.LOGGER.info("Family inventory: {} required members not listed yet, e.g. {}", todo.size(),
                String.join("; ", todo.stream().limit(5).toList()));
        if (gaps.isEmpty()) helper.succeed();
        else helper.fail(gaps.size() + " family gaps: " + String.join("; ", gaps.stream().limit(10).toList()));
    }
}
