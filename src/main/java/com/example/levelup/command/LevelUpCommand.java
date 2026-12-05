package com.example.levelup.command;

import com.example.levelup.data.ItemProgress;
import com.example.levelup.progression.LevelCurve;
import com.example.levelup.progression.ProgressionManager;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * Comando de PRUEBA (sin restricción de permisos a propósito):
 *   /itemxp info           -> nivel y XP del objeto en la mano
 *   /itemxp add <cantidad> -> añade XP al objeto en la mano
 * NOTA: no aplica los encantamientos por hitos; eso solo ocurre por uso real.
 */
public final class LevelUpCommand {

    private LevelUpCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("itemxp")
                        .then(Commands.literal("info").executes(LevelUpCommand::info))
                        .then(Commands.literal("add")
                                .then(Commands.argument("cantidad", LongArgumentType.longArg(1))
                                        .executes(LevelUpCommand::add)))
        );
    }

    private static int info(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Sostén un objeto en la mano principal."));
            return 0;
        }
        ItemProgress p = ProgressionManager.get(stack);
        String next = p.isMaxLevel() ? "nivel máximo" : p.xp() + " / " + LevelCurve.xpToNext(p.level()) + " XP";
        String text = stack.getHoverName().getString() + " | Nivel " + p.level() + " | " + next;
        ctx.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int add(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Sostén un objeto en la mano principal."));
            return 0;
        }
        long amount = LongArgumentType.getLong(ctx, "cantidad");
        ProgressionManager.Result result = ProgressionManager.addXp(stack, amount);
        if (result == null) {
            ctx.getSource().sendFailure(Component.literal("No se pudo añadir XP (nivel máximo o cantidad inválida)."));
            return 0;
        }
        String msg = result.leveledUp()
                ? "¡Subió de nivel! " + result.previousLevel() + " -> " + result.newLevel()
                : "+" + amount + " XP";
        ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }
}
