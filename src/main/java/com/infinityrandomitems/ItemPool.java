package com.infinityrandomitems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Candidate items for random drops + exclusion matching (items and blocks). */
public final class ItemPool {
    private static List<Item> pool;
    private static List<Pattern> itemPatterns;
    private static List<Pattern> blockPatterns;

    private ItemPool() {
    }

    public static synchronized void invalidate() {
        pool = null;
        itemPatterns = null;
        blockPatterns = null;
    }

    private static List<Pattern> compile(List<? extends String> globs) {
        List<Pattern> result = new ArrayList<>();
        for (String raw : globs) {
            String glob = raw.trim().toLowerCase(Locale.ROOT);
            if (glob.isEmpty()) {
                continue;
            }
            if (!glob.contains(":")) {
                glob = "minecraft:" + glob;
            }
            StringBuilder regex = new StringBuilder();
            for (char c : glob.toCharArray()) {
                if (c == '*') {
                    regex.append(".*");
                } else {
                    regex.append(Pattern.quote(String.valueOf(c)));
                }
            }
            result.add(Pattern.compile(regex.toString()));
        }
        return result;
    }

    private static boolean matches(List<Pattern> patterns, ResourceLocation id) {
        String s = id.toString();
        for (Pattern p : patterns) {
            if (p.matcher(s).matches()) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean isItemExcluded(ResourceLocation id) {
        if (itemPatterns == null) {
            itemPatterns = compile(Config.excludedItems());
        }
        return matches(itemPatterns, id);
    }

    public static synchronized boolean isBlockExcluded(ResourceLocation id) {
        if (blockPatterns == null) {
            blockPatterns = compile(Config.excludedBlocks());
        }
        return matches(blockPatterns, id);
    }

    /** All items from the registry (vanilla + every installed mod) that are not excluded, sorted by id. */
    public static synchronized List<Item> get() {
        if (pool == null) {
            List<Item> items = new ArrayList<>();
            for (Map.Entry<ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
                Item item = entry.getValue();
                if (item == Items.AIR || isItemExcluded(entry.getKey().location())) {
                    continue;
                }
                if (item.getDefaultInstance().isEmpty()) {
                    continue;
                }
                items.add(item);
            }
            items.sort(Comparator.comparing((Item i) -> BuiltInRegistries.ITEM.getKey(i).toString()));
            pool = items;
        }
        return pool;
    }
}
