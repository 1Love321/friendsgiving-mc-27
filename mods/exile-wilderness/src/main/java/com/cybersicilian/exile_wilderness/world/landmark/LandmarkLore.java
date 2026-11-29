package com.cybersicilian.exile_wilderness.world.landmark;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

/**
 * Generated lore: each landmark's book is assembled from its own name, founder and keeper and a few lines drawn
 * from its kind's pool, so no two read the same but all tell one story. The Starfall: a light that wandered the
 * sky for generations, watched by the Starwatch and paid for by the Artificers, who wanted to tune its Resonance,
 * until it fell into the Foundry. The books point toward the Foundry. Exile Core logs them in the Ledger later (#45).
 */
public final class LandmarkLore {
    private LandmarkLore() {
    }

    public static ItemStack observatoryLog(LandmarkPiece p, RandomSource rnd) {
        String toward = p.towardFoundry();
        int winters = 40 + rnd.nextInt(160);
        List<String> pages = new ArrayList<>();
        pages.add(p.name + ".\n\nRaised by " + p.founder + " of the Starwatch, " + winters
                + " winters before the Starfall, to chart the Wandering Light.");
        pages.add("The Artificers paid in brass for every sighting. They did not want to know where the Light was. They wanted to know when it would come close enough to tune.");
        List<String> nights = new ArrayList<>(List.of(
                "Night " + (100 + rnd.nextInt(800)) + ". The Light has a twin now. The others say it is a reflection on the glass. It is not.",
                "The dome's copper hums when the Light is high. Something far to the " + toward + " hums back.",
                "Clouds for nine nights. On the tenth the Light was larger, and the stars around it had gone out.",
                "An Artificer came with a sealed letter and a tuning fork. He struck the fork under the dome and wept.",
                "We have stopped writing down the Light's colour. It is no colour we have a word for.",
                "The needles of every compass in the house point " + toward + " now, and not north."));
        for (int i = 0; i < 2; i++) {
            pages.add(nights.remove(rnd.nextInt(nights.size())));
        }
        pages.add("It is not falling toward us. It is falling toward the Foundry, to the " + toward
                + ". We are leaving the instruments as they are. Someone should know where it went.\n\n- " + p.keeper + ", last keeper");
        return book("Night Log of " + p.name, p.keeper, pages);
    }

    static ItemStack book(String title, String author, List<String> pages) {
        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        List<Filterable<Component>> list = new ArrayList<>();
        for (String page : pages) {
            list.add(Filterable.passThrough(Component.literal(page)));
        }
        String t = title.length() > 32 ? title.substring(0, 32) : title;
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(t), author, 0, list, true));
        return stack;
    }
}
