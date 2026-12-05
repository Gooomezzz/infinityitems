package com.infinityrandomitems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

@Mod(InfinityRandomItems.MODID)
public class InfinityRandomItems {
    public static final String MODID = "infinityrandomitems";

    public InfinityRandomItems(IEventBus modEventBus, ModContainer container) {
        ModComponents.COMPONENTS.register(modEventBus);
        ModLootModifiers.SERIALIZERS.register(modEventBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modEventBus.addListener(InfinityRandomItems::onConfigLoad);
        modEventBus.addListener(InfinityRandomItems::onConfigReload);
    }

    private static void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == Config.SPEC) {
            ItemPool.invalidate();
        }
    }

    private static void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == Config.SPEC) {
            ItemPool.invalidate();
        }
    }
}
