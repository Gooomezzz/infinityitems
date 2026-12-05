package com.infinityrandomitems;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.core.registries.BuiltInRegistries;

/** /infinityrandom get <block> and /infinityrandom reroll <block> (permission level 2). */
@EventBusSubscriber(modid = InfinityRandomItems.MODID)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("infinityrandom")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("get")
                        .then(Commands.argument("block", ResourceArgument.resource(event.getBuildContext(), Registries.BLOCK))
                                .executes(ModCommands::get)))
                .then(Commands.literal("reroll")
                        .then(Commands.argument("block", ResourceArgument.resource(event.getBuildContext(), Registries.BLOCK))
                                .executes(ModCommands::reroll))));
    }

    private static Component itemName(ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        return new ItemStack(item).getHoverName();
    }

    private static int get(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ResourceLocation blockId = ResourceArgument.getResource(ctx, "block", Registries.BLOCK).key().location();
        ResourceLocation itemId = RandomItemsData.get(ctx.getSource().getServer()).peek(blockId);
        if (itemId == null) {
            ctx.getSource().sendSuccess(() -> Component.translatable("command.infinityrandomitems.none", blockId.toString()), false);
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("command.infinityrandomitems.get", blockId.toString(), itemName(itemId)), false);
        return 1;
    }

    private static int reroll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ResourceLocation blockId = ResourceArgument.getResource(ctx, "block", Registries.BLOCK).key().location();
        Item item = RandomItemsData.get(ctx.getSource().getServer()).reroll(blockId);
        if (item == null) {
            ctx.getSource().sendFailure(Component.translatable("command.infinityrandomitems.empty_pool"));
            return 0;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.infinityrandomitems.reroll", blockId.toString(), itemName(itemId)), true);
        return 1;
    }
}
