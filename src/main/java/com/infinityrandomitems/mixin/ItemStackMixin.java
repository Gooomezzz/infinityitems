package com.infinityrandomitems.mixin;

import com.infinityrandomitems.Config;
import com.infinityrandomitems.InfinityUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    /**
     * ItemStack#consume is what vanilla calls when an item is "used up" by placing a block, eating, drinking,
     * throwing, etc. Cancelling it for Infinity stacks keeps them intact. It is NOT used for moving stacks
     * between slots/containers or for taking crafting ingredients, so those keep working normally.
     */
    @Inject(method = "consume", at = @At("HEAD"), cancellable = true)
    private void iri$keepInfinityStack(int amount, LivingEntity entity, CallbackInfo ci) {
        if (InfinityUtil.isInfinity((ItemStack) (Object) this)) {
            ci.cancel();
        }
    }

    /** Infinity tools/armor never lose durability (config: infiniteDurability). */
    @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void iri$noDurabilityLoss(int damage, CallbackInfo ci) {
        if (Config.infiniteDurability() && InfinityUtil.isInfinity((ItemStack) (Object) this)) {
            ci.cancel();
        }
    }
}
