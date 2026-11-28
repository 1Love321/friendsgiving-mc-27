package com.cybersicilian.exile_core.food;

import com.cybersicilian.exile.rules.Food;
import com.cybersicilian.exile.rules.Spoilage;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Fired on the NeoForge game bus when a meal gives food poisoning (Design tab: Sickness; food from raw or spoiled
 * food). The sickness system listens and cancels it; if nothing does, the player gets a short nausea and poison.
 */
public final class FoodPoisoningEvent extends PlayerEvent implements ICancellableEvent {
    private final Food food;
    private final Spoilage.Stage stage;

    public FoodPoisoningEvent(Player player, Food food, Spoilage.Stage stage) {
        super(player);
        this.food = food;
        this.stage = stage;
    }

    public Food getFood() { return food; }

    public Spoilage.Stage getStage() { return stage; }
}
