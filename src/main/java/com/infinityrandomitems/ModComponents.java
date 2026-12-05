package com.infinityrandomitems;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, InfinityRandomItems.MODID);

    /** Custom Infinity property. Persistent (saved in worlds/chests/inventories) and synced to clients. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> INFINITY =
            COMPONENTS.register("infinity", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    private ModComponents() {
    }
}
