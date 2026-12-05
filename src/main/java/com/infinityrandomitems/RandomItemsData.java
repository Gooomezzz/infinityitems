package com.infinityrandomitems;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per-world block -> item assignments. Stored in the Overworld's data storage
 * (world/data/infinityrandomitems_assignments.dat), so it is shared by Overworld, Nether and End,
 * different for every world, and persists across restarts.
 */
public class RandomItemsData extends SavedData {
    private static final String NAME = InfinityRandomItems.MODID + "_assignments";

    private final long salt;
    private final Map<ResourceLocation, ResourceLocation> assignments = new TreeMap<>();

    private RandomItemsData(long salt) {
        this.salt = salt;
    }

    public static RandomItemsData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(RandomItemsData::create, RandomItemsData::load, null), NAME);
    }

    private static RandomItemsData create() {
        RandomItemsData data = new RandomItemsData(RandomSource.create().nextLong());
        data.setDirty();
        return data;
    }

    private static RandomItemsData load(CompoundTag tag, HolderLookup.Provider registries) {
        RandomItemsData data = new RandomItemsData(tag.getLong("salt"));
        ListTag list = tag.getList("assignments", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ResourceLocation block = ResourceLocation.tryParse(entry.getString("block"));
            ResourceLocation item = ResourceLocation.tryParse(entry.getString("item"));
            if (block != null && item != null) {
                data.assignments.put(block, item);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("salt", salt);
        ListTag list = new ListTag();
        for (Map.Entry<ResourceLocation, ResourceLocation> e : assignments.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putString("block", e.getKey().toString());
            entry.putString("item", e.getValue().toString());
            list.add(entry);
        }
        tag.put("assignments", list);
        return tag;
    }

    @Nullable
    public ResourceLocation peek(ResourceLocation blockId) {
        return assignments.get(blockId);
    }

    /** Returns the fixed item for this block type, creating (and saving) the assignment on first use. */
    @Nullable
    public Item getOrAssign(ResourceLocation blockId) {
        ResourceLocation current = assignments.get(blockId);
        if (current != null) {
            Optional<Item> existing = BuiltInRegistries.ITEM.getOptional(current);
            if (existing.isPresent() && existing.get() != Items.AIR && !ItemPool.isItemExcluded(current)) {
                return existing.get();
            }
        }
        return assign(blockId, RandomSource.create(salt ^ hash64(blockId.toString())));
    }

    @Nullable
    public Item reroll(ResourceLocation blockId) {
        return assign(blockId, RandomSource.create());
    }

    @Nullable
    private Item assign(ResourceLocation blockId, RandomSource random) {
        List<Item> pool = ItemPool.get();
        if (pool.isEmpty()) {
            return null;
        }
        Item pick = pool.get(random.nextInt(pool.size()));
        assignments.put(blockId, BuiltInRegistries.ITEM.getKey(pick));
        setDirty();
        return pick;
    }

    private static long hash64(String s) {
        long h = 0xcbf29ce484222325L;
        for (int i = 0; i < s.length(); i++) {
            h ^= s.charAt(i);
            h *= 0x100000001b3L;
        }
        return h;
    }
}
