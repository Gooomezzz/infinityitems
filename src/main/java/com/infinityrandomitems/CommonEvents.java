package com.infinityrandomitems;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = InfinityRandomItems.MODID)
public final class CommonEvents {
    private CommonEvents() {
    }

    /** Optional: random drop even with the wrong tool. */
    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (!event.canHarvest() && Config.harvestWithAnyTool() && RandomDrops.isRandomizable(event.getTargetBlock())) {
            event.setCanHarvest(true);
        }
    }

    /** Safety net for crafting systems that fire the vanilla events: results are never Infinity. */
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        InfinityUtil.strip(event.getCrafting());
    }

    @SubscribeEvent
    public static void onSmelted(PlayerEvent.ItemSmeltedEvent event) {
        InfinityUtil.strip(event.getSmelting());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ItemPool.invalidate();
    }
}
