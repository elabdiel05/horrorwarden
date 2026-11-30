package dev.horrorwarden.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.horrorwarden.api.HorrorWardenApi;
import dev.horrorwarden.entity.HorrorWardenEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class WardenCommands {
private WardenCommands() {
}

public static void register() {
    CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> build(dispatcher));
}

private static void build(CommandDispatcher<ServerCommandSource> dispatcher) {
    dispatcher.register(CommandManager.literal("horrorwarden")
            .requires(src -> src.hasPermissionLevel(2))
            .then(CommandManager.literal("summon")
                    .executes(ctx -> summon(ctx.getSource(), BlockPos.ofFloored(ctx.getSource().getPosition())))
                    .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                            .executes(ctx -> summon(ctx.getSource(),
                                    BlockPosArgumentType.getLoadedBlockPos(ctx, "pos"))))));
}

private static int summon(ServerCommandSource src, BlockPos pos) {
    HorrorWardenEntity w = HorrorWardenApi.trySummon(src.getWorld(), pos, src.getEntity(), true);
    if (w == null) {
        src.sendError(Text.literal("No se pudo invocar al Horror Warden (sin espacio libre cerca de la posicion)."));
        return 0;
    }
    src.sendFeedback(() -> Text.literal("Horror Warden invocado cerca de "
            + pos.getX() + " " + pos.getY() + " " + pos.getZ()), true);
    return 1;
}
}