package com.infinityrandomitems.mixin;

import com.infinityrandomitems.InfinityUtil;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultContainer.class)
public abstract class ResultContainerMixin {

    /**
     * Every result slot (crafting table, smithing table, stonecutter, anvil, grindstone...) is backed by a
     * ResultContainer. Stripping Infinity here guarantees the displayed result, shift-click results and the
     * taken result are all normal items, even for recipes that copy components from their inputs
     * (armor dyeing, smithing, banners, shields...).
     */
    @Inject(method = "setItem", at = @At("HEAD"))
    private void iri$stripInfinityFromResult(int slot, ItemStack stack, CallbackInfo ci) {
        InfinityUtil.strip(stack);
    }
}
