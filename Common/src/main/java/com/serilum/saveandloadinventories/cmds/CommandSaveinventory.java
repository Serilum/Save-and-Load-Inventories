package com.serilum.saveandloadinventories.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.natamus.collective.functions.MessageFunctions;
import com.natamus.collective.functions.StringFunctions;
import com.serilum.saveandloadinventories.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.player.Player;

public class CommandSaveinventory {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(getSaveInventoryCommand("saveinventory"));
		dispatcher.register(getSaveInventoryCommand("si"));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> getSaveInventoryCommand(String commandName) {
		return Commands.literal(commandName).requires((iCommandSender) -> iCommandSender.permissions().hasPermission(Permissions.COMMANDS_ADMIN))
			.then(Commands.argument("inventory-name", StringArgumentType.word())
			.executes((command) -> {
				return saveOwnInventory(command);
			})
			.then(Commands.argument("player", EntityArgument.player())
			.executes((command) -> {
				return saveInventory(command, EntityArgument.getPlayer(command, "player"));
			})));
	}

	private static int saveOwnInventory(CommandContext<CommandSourceStack> command) {
		CommandSourceStack source = command.getSource();
		Player player;
		try {
			player = source.getPlayerOrException();
		}
		catch (CommandSyntaxException ex) {
			MessageFunctions.sendTranslatableMessage(source, "collective.shared.message.playeronly", ChatFormatting.RED);
			return 1;
		}

		return saveInventory(command, player);
	}

	private static int saveInventory(CommandContext<CommandSourceStack> command, Player player) {
		CommandSourceStack source = command.getSource();

		String inventoryName = StringArgumentType.getString(command, "inventory-name").toLowerCase();
		if (inventoryName.isBlank()) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.inventorynameinvalid", ChatFormatting.RED, inventoryName);
			return 0;
		}

		String inventoryString = Util.getPlayerInventoryString(player);
		if (StringFunctions.sequenceCount(inventoryString, "\n") < 40) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.somethingwentwrongwhilegenerating", ChatFormatting.RED);
			return 0;
		}

		if (!Util.writeGearStringToFile(inventoryName, inventoryString)) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.somethingwentwrongwhile", ChatFormatting.RED, inventoryName);
			return 0;
		}

		if (player.equals(source.getEntity())) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.successfullysavedinventory", ChatFormatting.DARK_GREEN, inventoryName);
		}
		else {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.savedinventoryofplayer", ChatFormatting.DARK_GREEN, player.getName().getString(), inventoryName);
		}

		MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.loadcommandloadinventory", ChatFormatting.DARK_GREEN, inventoryName);
		return 1;
	}
}
