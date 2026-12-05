package com.aaaa0ggmc.legacyroom.core;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class LegacyRoomCommand extends CommandBase {

    @Override
    public String getName() {
        return "legacyroom";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/legacyroom tp <level_0|level_1|level_2|level_37|level_4|level_5|level_94|level_11|overworld> | /legacyroom levels";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(getUsage(sender)));
            return;
        }
        if ("levels".equalsIgnoreCase(args[0])) {
            StringBuilder sb = new StringBuilder("LegacyRoom dimensions: ");
            for (LevelId lvl : LevelId.values()) {
                sb.append(lvl.getKey()).append('=').append(lvl.getDimensionId()).append(' ');
            }
            sender.sendMessage(new TextComponentString(sb.toString().trim()));
            return;
        }
        if ("tp".equalsIgnoreCase(args[0]) && args.length >= 2) {
            EntityPlayerMP player = getCommandSenderAsPlayer(sender);
            if ("overworld".equalsIgnoreCase(args[1]) || "return".equalsIgnoreCase(args[1])) {
                BackroomsTeleporter.returnToOverworld(player);
                return;
            }
            LevelId target = LevelId.fromKey(args[1]);
            if (target == null) {
                throw new CommandException("Unknown level: " + args[1]);
            }
            BackroomsTeleporter.sendToLevel(player, target);
            return;
        }
        sender.sendMessage(new TextComponentString(getUsage(sender)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, Arrays.asList("tp", "levels"));
        }
        if (args.length == 2 && "tp".equalsIgnoreCase(args[0])) {
            List<String> opts = new ArrayList<>();
            opts.add("overworld");
            for (LevelId lvl : LevelId.values()) {
                opts.add(lvl.getKey());
            }
            return getListOfStringsMatchingLastWord(args, opts);
        }
        return Collections.emptyList();
    }
}
