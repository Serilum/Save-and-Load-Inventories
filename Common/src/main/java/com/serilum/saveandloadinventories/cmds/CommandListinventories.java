package com.serilum.saveandloadinventories.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.serilum.collective.functions.MessageFunctions;
import com.serilum.saveandloadinventories.util.Util;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

public class CommandListinventories {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("listinventories").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
			.executes((command) -> {
				CommandSourceStack source = command.getSource();
				
				MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.savedinventories", ChatFormatting.DARK_GREEN, Util.getListOfInventories());
				return 1;
			})
		);
	}
}
