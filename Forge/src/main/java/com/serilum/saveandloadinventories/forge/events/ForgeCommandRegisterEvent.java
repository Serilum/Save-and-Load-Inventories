package com.serilum.saveandloadinventories.forge.events;

import com.mojang.brigadier.CommandDispatcher;
import com.serilum.saveandloadinventories.cmds.CommandDeleteinventory;
import com.serilum.saveandloadinventories.cmds.CommandListinventories;
import com.serilum.saveandloadinventories.cmds.CommandLoadinventory;
import com.serilum.saveandloadinventories.cmds.CommandSaveinventory;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ForgeCommandRegisterEvent {
	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent e) {
		CommandDispatcher<CommandSourceStack> dispatcher = e.getDispatcher();

		CommandDeleteinventory.register(dispatcher);
		CommandListinventories.register(dispatcher);
		CommandLoadinventory.register(dispatcher);
		CommandSaveinventory.register(dispatcher);
	}
}
