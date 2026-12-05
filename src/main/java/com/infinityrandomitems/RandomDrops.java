package com.infinityrandomitems;

import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class RandomDrops {
    private RandomDrops() {
    }

    /** Whether this block state takes part in the random-drop system. */
    public static boolean isRandomizable(BlockState state) {
        if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
            return false;
        }
        return !ItemPool.isBlockExcluded(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    /**
     * Second halves of multi-block blocks never produce vanilla loot, so they must not produce a random item
     * either (otherwise a door or a bed would drop twice).
     */
    public static boolean isSecondaryPart(BlockState state) {
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return true;
        }
        if (state.hasProperty(BlockStateProperties.BED_PART)
                && state.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT) {
            return true;
        }
        return state.getBlock() instanceof PistonHeadBlock || state.getBlock() instanceof MovingPistonBlock;
    }

    /** Builds the Infinity reward stack for a block type, or EMPTY if no item can be chosen. */
    public static ItemStack createReward(MinecraftServer server, Block block, int count) {
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
        Item item = RandomItemsData.get(server).getOrAssign(blockId);
        return stackFor(item, count);
    }

    public static ItemStack stackFor(@Nullable Item item, int count) {
        if (item == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(item, Math.max(1, Math.min(count, item.getDefaultMaxStackSize())));
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return InfinityUtil.makeInfinity(stack);
    }
}
