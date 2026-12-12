package com.serilum.saveandloadinventories.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.serilum.collective.functions.MessageFunctions;
import com.serilum.saveandloadinventories.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public class CommandLoadinventory {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(getLoadInventoryCommand("loadinventory"));
		dispatcher.register(getLoadInventoryCommand("li"));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> getLoadInventoryCommand(String commandName) {
		return Commands.literal(commandName).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
			.then(Commands.argument("inventory-name", StringArgument.word())
			.suggests(SuggestionProviders.serverOnly((server, context, builder) -> {
				return Util.suggestInventoryNames(builder);
			}))
			.executes((command) -> {
				return loadOwnInventory(command);
			})
			.then(Commands.argument("targets", EntityArgument.players())
			.executes((command) -> {
				return loadInventory(command, EntityArgument.getPlayers(command, "targets"));
			})));
	}

	private static int loadOwnInventory(CommandContext<CommandSourceStack> command) {
		CommandSourceStack source = command.getSource();
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		}
		catch (CommandSyntaxException ex) {
			MessageFunctions.sendTranslatableMessage(source, "collective.shared.message.playeronly", ChatFormatting.RED);
			return 1;
		}

		return loadInventory(command, List.of(player));
	}

	private static int loadInventory(CommandContext<CommandSourceStack> command, Collection<ServerPlayer> targets) {
		CommandSourceStack source = command.getSource();

		String inventoryName = StringArgument.getString(command, "inventory-name").toLowerCase();
		if (inventoryName.isBlank()) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.inventorynameinvalid", ChatFormatting.RED, inventoryName);
			return 0;
		}

		String inventoryString = Util.getGearStringFromFile(inventoryName);
		if (inventoryString.isEmpty()) {
			MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.unableloadcontent", ChatFormatting.RED, inventoryName);
			return 0;
		}

		for (ServerPlayer target : targets) {
			Util.setPlayerInventoryFromString(target, inventoryString);

			if (target.equals(source.getEntity())) {
				MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.loadedowninventory", ChatFormatting.DARK_GREEN, inventoryName);
			}
			else {
				MessageFunctions.sendTranslatableMessage(source, "collective.saveandloadinventories.message.successfullyloadedinventory", ChatFormatting.DARK_GREEN, inventoryName, target.getName().getString());
				MessageFunctions.sendTranslatableMessage(target, "collective.saveandloadinventories.message.inventoryreplacedpreset", ChatFormatting.DARK_GREEN, inventoryName);
			}
		}

		return targets.size();
	}
}
