package com.infinityrandomitems;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Common config: config/infinityrandomitems-common.toml */
public final class Config {
    public static final List<String> DEFAULT_EXCLUDED_ITEMS = List.of(
            "minecraft:command_block",
            "minecraft:chain_command_block",
            "minecraft:repeating_command_block",
            "minecraft:command_block_minecart",
            "minecraft:structure_block",
            "minecraft:structure_void",
            "minecraft:jigsaw",
            "minecraft:barrier",
            "minecraft:light",
            "minecraft:debug_stick",
            "minecraft:knowledge_book",
            "minecraft:spawner",
            "minecraft:trial_spawner",
            "minecraft:vault",
            "minecraft:reinforced_deepslate",
            "minecraft:bedrock",
            "minecraft:end_portal_frame",
            "minecraft:petrified_oak_slab",
            "minecraft:budding_amethyst",
            "minecraft:*_spawn_egg");

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_ITEMS = BUILDER
            .comment("Items that can NEVER be chosen as a random drop.",
                    "Format: 'modid:item' or a glob with '*', e.g. 'minecraft:*_spawn_egg' or 'somemod:*'.",
                    "Changing this only affects NEW assignments. If an already assigned item becomes excluded,",
                    "that block type is re-rolled the next time it drops something.")
            .defineListAllowEmpty("excludedItems", DEFAULT_EXCLUDED_ITEMS, () -> "minecraft:example", Config::isString);

    private static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_BLOCKS = BUILDER
            .comment("Blocks that keep their normal vanilla drops (no random drop). Same format as excludedItems.")
            .defineListAllowEmpty("excludedBlocks", List.of(), () -> "minecraft:example", Config::isString);

    private static final ModConfigSpec.IntValue DROP_COUNT_MIN = BUILDER
            .comment("Minimum amount of items given per broken block.")
            .defineInRange("dropCountMin", 1, 1, 64);

    private static final ModConfigSpec.IntValue DROP_COUNT_MAX = BUILDER
            .comment("Maximum amount of items given per broken block (clamped to the item's max stack size).")
            .defineInRange("dropCountMax", 1, 1, 64);

    private static final ModConfigSpec.BooleanValue DROP_WHEN_VANILLA_EMPTY = BUILDER
            .comment("If true, blocks whose vanilla loot is empty (glass, ice, spawner... or the wrong tool) still give the random item.",
                    "Second halves of doors, tall plants and beds never give an extra item.")
            .define("dropWhenVanillaDropsNothing", true);

    private static final ModConfigSpec.BooleanValue HARVEST_WITH_ANY_TOOL = BUILDER
            .comment("If true, every block gives its random drop even with the wrong tool (e.g. stone by hand).",
                    "If false, vanilla rules apply: no drop if the block requires a tool you are not using.")
            .define("harvestWithAnyTool", false);

    private static final ModConfigSpec.BooleanValue INFINITE_DURABILITY = BUILDER
            .comment("If true, Infinity tools/weapons/armor never lose durability.")
            .define("infiniteDurability", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }

    private static boolean isString(Object o) {
        return o instanceof String;
    }

    public static List<? extends String> excludedItems() {
        try {
            return EXCLUDED_ITEMS.get();
        } catch (IllegalStateException e) {
            return DEFAULT_EXCLUDED_ITEMS;
        }
    }

    public static List<? extends String> excludedBlocks() {
        try {
            return EXCLUDED_BLOCKS.get();
        } catch (IllegalStateException e) {
            return List.of();
        }
    }

    public static int dropCountMin() {
        try {
            return DROP_COUNT_MIN.get();
        } catch (IllegalStateException e) {
            return 1;
        }
    }

    public static int dropCountMax() {
        try {
            return DROP_COUNT_MAX.get();
        } catch (IllegalStateException e) {
            return 1;
        }
    }

    public static boolean dropWhenVanillaEmpty() {
        try {
            return DROP_WHEN_VANILLA_EMPTY.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    public static boolean harvestWithAnyTool() {
        try {
            return HARVEST_WITH_ANY_TOOL.get();
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public static boolean infiniteDurability() {
        try {
            return INFINITE_DURABILITY.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
