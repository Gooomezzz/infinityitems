package com.infinityrandomitems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public final class InfinityUtil {
    private InfinityUtil() {
    }

    public static boolean isInfinity(ItemStack stack) {
        if (stack.isEmpty() || !ModComponents.INFINITY.isBound()) {
            return false;
        }
        return stack.getOrDefault(ModComponents.INFINITY.get(), false);
    }

    public static ItemStack makeInfinity(ItemStack stack) {
        stack.set(ModComponents.INFINITY.get(), true);
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return stack;
    }

    /** Removes the Infinity property (and the glint we added) from a stack, in place. */
    public static void strip(ItemStack stack) {
        if (stack.isEmpty() || !ModComponents.INFINITY.isBound() || !stack.has(ModComponents.INFINITY.get())) {
            return;
        }
        stack.remove(ModComponents.INFINITY.get());
        if (!stack.getItem().components().has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
            stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }
}
