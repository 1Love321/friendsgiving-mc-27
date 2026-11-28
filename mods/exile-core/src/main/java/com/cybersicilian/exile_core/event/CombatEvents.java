package com.cybersicilian.exile_core.event;

import com.cybersicilian.exile.rules.Skill;
import com.cybersicilian.exile.rules.SkillRules;
import com.cybersicilian.exile_core.ExileCore;
import com.cybersicilian.exile_core.data.ExileXp;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Combat skills (design bible: Combat skills). Damage dealt trains the weapon's class, chosen by the item tags
 * {@code exile_core:weapons/blades|blunt|polearms}; a thrown spear trains Polearms and anything else shot trains
 * Archery; damage taken trains Defense. Exile Tinkers adds its tools to those tags. XP follows the level gap:
 * monsters below your skill give less, above give more.
 */
public final class CombatEvents {
    static final double XP_PER_DAMAGE = 4.0;
    static final double DEFENSE_XP_PER_DAMAGE = 2.0;

    static final TagKey<Item> BLADES = tag("blades");
    static final TagKey<Item> BLUNT = tag("blunt");
    static final TagKey<Item> POLEARMS = tag("polearms");
    /** Thrown spears (the trident, a Tinkers javelin) train Polearms; every other projectile trains Archery. */
    static final TagKey<EntityType<?>> THROWN_POLEARMS = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "projectiles/polearms"));

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ExileCore.MODID, "weapons/" + name));
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post event) {
        float dealt = event.getNewDamage();
        if (dealt <= 0) return;
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()) {
            Skill skill = skillFor(source, attacker);
            if (skill != null) {
                double gap = SkillRules.levelGapFactor(MobLevels.of(event.getEntity(), attacker, skill), ExileXp.of(attacker).level(skill));
                ExileXp.award(attacker, skill, dealt * XP_PER_DAMAGE * gap);
            }
        }
        if (event.getEntity() instanceof ServerPlayer victim && source.getEntity() != null) {
            double gap = SkillRules.levelGapFactor(MobLevels.of(source.getEntity(), victim, Skill.DEFENSE), ExileXp.of(victim).level(Skill.DEFENSE));
            ExileXp.award(victim, Skill.DEFENSE, dealt * DEFENSE_XP_PER_DAMAGE * gap);
        }
    }

    /** The skill a hit trains: a thrown spear Polearms, anything else shot Archery, else the held weapon's class. */
    public static Skill skillFor(DamageSource source, ServerPlayer attacker) {
        if (source.getDirectEntity() instanceof Projectile shot) return shot.getType().is(THROWN_POLEARMS) ? Skill.POLEARMS : Skill.ARCHERY;
        return classOf(attacker.getMainHandItem());
    }

    public static Skill classOf(ItemStack weapon) {
        if (weapon.is(BLADES)) return Skill.BLADES;
        if (weapon.is(BLUNT)) return Skill.BLUNT;
        if (weapon.is(POLEARMS)) return Skill.POLEARMS;
        return null; // bare hands and tools train nothing
    }
}
