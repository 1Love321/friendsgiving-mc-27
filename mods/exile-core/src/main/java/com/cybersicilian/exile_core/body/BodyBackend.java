package com.cybersicilian.exile_core.body;

import com.cybersicilian.exile.rules.body.BodyHealth;
import com.cybersicilian.exile.rules.body.BodyPart;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Where part health is stored (Design tab: redundancy table, Health: First Aid New, no second health mod). The pack
 * runs {@code compat.FirstAidBackend}; without First Aid the body is inert and hurts fall back to vanilla damage.
 */
public interface BodyBackend {
    /** Whether part health exists at all. */
    boolean present();

    /** The six parts read from the store, or null when there is none. */
    BodyHealth read(ServerPlayer player);

    /** Takes health from one part; kills the player when that part is fatal and reaches zero. */
    void damage(ServerPlayer player, BodyPart part, float amount, DamageSource source);

    /** Heals one part; returns what was healed. */
    float heal(ServerPlayer player, BodyPart part, float amount);

    /** Sets a part's maximum (Vitality). */
    void setMax(ServerPlayer player, BodyPart part, int max);

    /** The store without part health: hurts become plain vanilla damage. */
    BodyBackend NONE = new BodyBackend() {
        @Override public boolean present() { return false; }
        @Override public BodyHealth read(ServerPlayer player) { return null; }
        @Override public void damage(ServerPlayer player, BodyPart part, float amount, DamageSource source) {
            player.hurt(source, amount);
        }
        @Override public float heal(ServerPlayer player, BodyPart part, float amount) {
            player.heal(amount);
            return amount;
        }
        @Override public void setMax(ServerPlayer player, BodyPart part, int max) {}
    };
}
