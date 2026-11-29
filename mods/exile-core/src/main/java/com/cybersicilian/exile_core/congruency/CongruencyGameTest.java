package com.cybersicilian.exile_core.congruency;

import com.cybersicilian.exile.rules.congruency.CongruencyAudit;
import com.cybersicilian.exile_core.ExileCore;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The congruency audit as a game test ({@code ./gradlew runGameTestServer}): it fails while any family has a gap
 * that no documented exception covers, so new content can't slip into the pack half-wired.
 */
@GameTestHolder(ExileCore.MODID)
@PrefixGameTestTemplate(false)
public final class CongruencyGameTest {
    private CongruencyGameTest() {}

    @GameTest(template = "empty")
    public static void everyPieceWorksWithItsSiblingsSystems(GameTestHelper helper) {
        List<CongruencyAudit.Gap> gaps = Congruency.run(helper.getLevel().getServer());
        if (gaps.isEmpty()) {
            helper.succeed();
            return;
        }
        String first = gaps.stream().limit(10).map(g -> g.family() + ":" + g.member() + " lacks " + g.trait())
                .collect(Collectors.joining("; "));
        helper.fail(gaps.size() + " congruency gaps (logs/exile-congruency.txt has all): " + first);
    }
}
