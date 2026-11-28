package com.cybersicilian.exile_core.body;

import com.cybersicilian.exile.rules.body.BodyPart;
import com.cybersicilian.exile.rules.body.Treatments.Treatment;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A bandage or a splint (Design tab: The body, "Treated by"). No screen: hold use to dress the part that most needs
 * it, or use it on a friend to dress theirs. Treating trains nothing; making it trains its own skill.
 */
public final class TreatmentItem extends Item {
    private static final int USE_TICKS = 40;
    private final Treatment treatment;

    public TreatmentItem(Properties properties, Treatment treatment) {
        super(properties);
        this.treatment = treatment;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!ExileBody.present()) return InteractionResultHolder.pass(player.getItemInHand(hand));
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { return USE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) apply(stack, player, player);
        return stack;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player)) return InteractionResult.PASS;
        if (user instanceof ServerPlayer healer && target instanceof ServerPlayer patient) apply(stack, healer, patient);
        return InteractionResult.sidedSuccess(user.level().isClientSide());
    }

    private void apply(ItemStack stack, ServerPlayer healer, ServerPlayer patient) {
        Optional<BodyPart> part = ExileBody.treatNeediest(patient, treatment);
        if (part.isEmpty()) {
            healer.displayClientMessage(Component.translatable("exile_core.body.nothing_to_treat"), true);
            return;
        }
        stack.consume(1, healer);
        Component what = Component.translatable("exile_core.body.treatment." + treatment.name().toLowerCase(java.util.Locale.ROOT));
        healer.displayClientMessage(Component.translatable("exile_core.body.treated", what, ExileBody.name(part.get())), true);
    }
}
