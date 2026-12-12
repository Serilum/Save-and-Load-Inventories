package com.serilum.saveandloadinventories.neoforge.events;

import com.mojang.brigadier.CommandDispatcher;
import com.serilum.saveandloadinventories.cmds.CommandDeleteinventory;
import com.serilum.saveandloadinventories.cmds.CommandListinventories;
import com.serilum.saveandloadinventories.cmds.CommandLoadinventory;
import com.serilum.saveandloadinventories.cmds.CommandSaveinventory;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;

public class NeoForgeCommandRegisterEvent {
	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent e) {
		CommandDispatcher<CommandSourceStack> dispatcher = e.getDispatcher();

		CommandDeleteinventory.register(dispatcher);
		CommandListinventories.register(dispatcher);
		CommandLoadinventory.register(dispatcher);
		CommandSaveinventory.register(dispatcher);
	}
}
