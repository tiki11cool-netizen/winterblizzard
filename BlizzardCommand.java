package com.winter.blizzard;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

/** /blizzard [toggle | on | off] */
public final class BlizzardCommand {
    private BlizzardCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("blizzard")
                        .executes(context -> status(context.getSource()))
                        .then(CommandManager.literal("toggle")
                                .executes(context -> set(context.getSource(), !BlizzardConfig.isEnabled())))
                        .then(CommandManager.literal("on")
                                .executes(context -> set(context.getSource(), true)))
                        .then(CommandManager.literal("off")
                                .executes(context -> set(context.getSource(), false)))));
    }

    private static int set(ServerCommandSource source, boolean value) {
        BlizzardConfig.setEnabled(value);
        source.sendFeedback(() -> stateText(value), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int status(ServerCommandSource source) {
        source.sendFeedback(() -> stateText(BlizzardConfig.isEnabled()), false);
        return Command.SINGLE_SUCCESS;
    }

    private static Text stateText(boolean enabled) {
        return Text.translatable(enabled ? "command.winterblizzard.on" : "command.winterblizzard.off");
    }
}
