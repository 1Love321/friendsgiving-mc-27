package com.cybersicilian.exile_core.alchemy;

import com.cybersicilian.exile.rules.alchemy.BrewKind;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Alchemy's game events: brews ticking on players, flask charges refilled by kills (Alchemy tab: "charges, refilled
 * by kills, as in Path of Exile"), coatings worn off hit by hit, the Bramble flask, the removed brewing stand, and
 * the {@code /exile alchemy} debug commands.
 */
public final class AlchemyEvents {
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) AlchemyEffects.tick(p);
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) AlchemyEffects.restoreModifiers(p);
    }

    /** Death ends every active brew; the Ledger stays. */
    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!e.isEndConquered()) AlchemyEffects.data(e.getEntity()).clearActive();
        else if (e.getEntity() instanceof ServerPlayer p) AlchemyEffects.restoreModifiers(p);
    }

    /** Each kill of a hostile creature refills one charge in every flask the killer carries. */
    @SubscribeEvent
    public void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(e.getEntity() instanceof Enemy)) return;
        for (ItemStack s : p.getInventory().items) refill(s);
        for (ItemStack s : p.getInventory().offhand) refill(s);
    }

    private static void refill(ItemStack s) {
        if (!(s.getItem() instanceof BrewItem bi) || bi.kind() != BrewKind.FLASK) return;
        AlchemyComponents.Brew brew = BrewItem.brew(s);
        if (brew != null && brew.charges() < brew.maxCharges()) s.set(AlchemyRegistry.BREW.get(), brew.withCharges(brew.charges() + 1));
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide()) return;
        if (e.getSource().is(DamageTypes.THORNS)) return;
        if (e.getSource().getEntity() instanceof LivingEntity attacker && e.getSource().getDirectEntity() == attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            AlchemyComponents.Coating coating = weapon.get(AlchemyRegistry.COATING.get());
            if (coating != null) {
                AlchemyEffects.coatingHit(victim, coating);
                if (coating.hits() <= 1) weapon.remove(AlchemyRegistry.COATING.get());
                else weapon.set(AlchemyRegistry.COATING.get(), new AlchemyComponents.Coating(coating.effect(), coating.grade(),
                        coating.hits() - 1, coating.maxHits()));
            }
            if (victim instanceof ServerPlayer p && !e.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
                int bramble = AlchemyEffects.level(p, "bramble");
                if (bramble > 0) attacker.hurt(p.damageSources().thorns(p), bramble);
            }
        }
    }

    /** Vanilla brewing is removed (Materials tab: one brewing method, the cauldron map). */
    @SubscribeEvent
    public void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (e.getLevel().getBlockState(e.getPos()).is(Blocks.BREWING_STAND)) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
            if (!e.getLevel().isClientSide()) e.getEntity().displayClientMessage(Component.translatable("exile_core.alchemy.no_brewing_stand"), true);
        }
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) { register(e.getDispatcher()); }

    /** {@code /exile alchemy fill <map>} fills the cauldron you look at with any base (for testing bases not yet made). */
    static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("exile").then(Commands.literal("alchemy")
                .then(Commands.literal("fill").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("map", StringArgumentType.word()).executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            String id = StringArgumentType.getString(ctx, "map");
                            AlchemyTables.MapEntry m = AlchemyTables.map(id);
                            if (m == null) {
                                ctx.getSource().sendFailure(Component.translatable("exile_core.alchemy.unknown_map", id));
                                return 0;
                            }
                            HitResult hit = p.pick(5, 0, false);
                            if (hit instanceof BlockHitResult bh
                                    && p.level().getBlockEntity(bh.getBlockPos()) instanceof AlchemistCauldronBlockEntity be) {
                                be.reset();
                                be.fill(m, p);
                                ctx.getSource().sendSuccess(() -> Component.translatable("exile_core.alchemy.filled",
                                        Component.translatable("exile_core.alchemy.map." + id)), false);
                                return 1;
                            }
                            ctx.getSource().sendFailure(Component.translatable("exile_core.alchemy.look_at_cauldron"));
                            return 0;
                        })))
                .then(Commands.literal("ledger").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    AlchemyData data = AlchemyEffects.data(p);
                    ctx.getSource().sendSuccess(() -> Component.literal("Ledger: " + String.join(", ", data.ledger())
                            + "\nElements: " + String.join(", ", data.elements())), false);
                    return 1;
                }))));
    }
}
