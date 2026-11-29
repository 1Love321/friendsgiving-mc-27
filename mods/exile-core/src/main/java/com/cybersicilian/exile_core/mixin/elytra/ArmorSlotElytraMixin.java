package com.cybersicilian.exile_core.mixin.elytra;

import com.cybersicilian.exile_core.inventory.PackRows;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A pack (the elytra among them) is worn on the back, so vanilla's armour slots refuse it, placed or shift-clicked. */
@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
abstract class ArmorSlotElytraMixin {
    @Shadow @Final private EquipmentSlot slot;

    @Inject(method = "mayPlace(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void exile$backOnly(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot.isArmor() && PackRows.wornOnBack(stack)) cir.setReturnValue(false);
    }
}
