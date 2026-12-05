package com.infinityrandomitems;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Global loot modifier: REPLACES the whole drop list of any block loot table with the block type's
 * fixed random Infinity item. Replacing (instead of adding) guarantees there are no extra vanilla drops
 * and no duplicates.
 */
public class RandomDropsModifier extends LootModifier {
    public static final MapCodec<RandomDropsModifier> CODEC =
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, RandomDropsModifier::new));

    public RandomDropsModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // Only block loot tables carry BLOCK_STATE (chests, mobs, fishing, archaeology... do not).
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null || !RandomDrops.isRandomizable(state)) {
            return generatedLoot;
        }

        boolean vanillaEmpty = true;
        for (ItemStack stack : generatedLoot) {
            if (!stack.isEmpty()) {
                vanillaEmpty = false;
                break;
            }
        }
        if (vanillaEmpty && (!Config.dropWhenVanillaEmpty() || RandomDrops.isSecondaryPart(state))) {
            return generatedLoot;
        }

        ServerLevel level = context.getLevel();
        int min = Config.dropCountMin();
        int max = Math.max(min, Config.dropCountMax());
        int count = min == max ? min : min + context.getRandom().nextInt(max - min + 1);

        ItemStack reward = RandomDrops.createReward(level.getServer(), state.getBlock(), count);
        if (reward.isEmpty()) {
            return generatedLoot; // nothing could be chosen: keep vanilla behaviour instead of losing the drop
        }

        ObjectArrayList<ItemStack> result = new ObjectArrayList<>();
        // Never destroy player items: e.g. a shulker box's contents are stored in its vanilla drop.
        for (ItemStack original : generatedLoot) {
            ItemContainerContents contents = original.get(DataComponents.CONTAINER);
            if (contents != null) {
                for (ItemStack inner : contents.nonEmptyItems()) {
                    result.add(inner.copy());
                }
            }
        }
        result.add(reward);
        return result;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
