package com.jowhjy.hidecoords.command;

import com.jowhjy.hidecoords.Hidecoords;
import com.jowhjy.hidecoords.Offset;
import com.jowhjy.hidecoords.util.HasCoordOffset;
import com.jowhjy.hidecoords.util.IServerPlayerEntityMixin;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class CoordoffsetCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess)
    {
        dispatcher.register(Commands.literal("coordoffset").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
                .then(Commands.literal("get")
                        .executes(context -> executeGet(context.getSource())))
                .then(Commands.literal("set")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                            .executes(context -> executeSet(context.getSource(), BlockPosArgument.getBlockPos(context, "pos"))))
                        .then(Commands.literal("none")
                            .executes(context -> executeSetNone(context.getSource())))));
    }

    private static int executeSetNone(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        player.hidecoords$setShouldOffset(false);
        Hidecoords.resendDataAfterOffsetChange(player);
        source.sendSuccess(() -> Component.literal("You should now be receiving true coordinates. Entities may take a while to show their correct position."), false);
        return 1;
    }

    private static int executeGet(CommandSourceStack source) throws CommandSyntaxException {
        Offset result = ((HasCoordOffset)source.getPlayerOrException().connection).hidecoords$getCoordOffset();
        source.sendSuccess(() -> Component.literal("Your offset is " + result.getBlockPos().toShortString()), false);
        return 1;
    }

    private static int executeSet(CommandSourceStack source, BlockPos pos) throws CommandSyntaxException {
        Offset newOffset = Offset.zeroAtLocation(pos);
        ServerPlayer player = source.getPlayerOrException();

        source.sendSuccess(() -> Component.literal(pos.toShortString() + " is now in the 0,0 chunk for you. Entities may take a while to show their correct position."), false);

        //a player who was exempt until now still has true coordinates on their client, so the data has to be resent even if the offset value itself doesn't change
        boolean wasExempt = player.hidecoords$shouldNotOffset();

        player.hidecoords$setShouldOffset(true);

        if (!wasExempt && newOffset.equals(((HasCoordOffset) player.connection).hidecoords$getCoordOffset())) return 0;

        ((HasCoordOffset)player.connection).hidecoords$setCoordOffset(newOffset, true);

        return 1;
    }
}
