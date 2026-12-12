package com.serilum.saveandloadinventories.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.natamus.collective.functions.MessageFunctions;
import com.serilum.saveandloadinventories.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;

public class CommandDeleteinventory {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(getDeleteInventoryCommand("deleteinventory"));
		dispatcher.register(getDeleteInventoryCommand("di"));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> getDeleteInventoryCommand(String commandName) {
		return Commands.literal(commandName).requires((iCommandSender) -> iCommandSender.permissions().hasPermission(Permissions.COMMANDS_ADMIN))
			.then(Commands.argument("inventory-name", StringArgumentType.word())
			.suggests((context, builder) -> {
				return Util.suggestInventoryNames(builder);
			})
			.executes((command) -> {
				return deleteInventory(command);
			}));
	}

	private static int deleteInventory(CommandContext<CommandSourceStack> command) {
		CommandSourceStack source = command.getSource();

		String inventoryName = StringArgumentType.getString(command, "inventory-name").toLowerCase();
		if (!Util.deleteInventoryFile(inventoryName)) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.unablefindinventory", ChatFormatting.RED, inventoryName);
			return 0;
		}

		MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.deletedinventory", ChatFormatting.DARK_GREEN, inventoryName);
		return 1;
	}
}
