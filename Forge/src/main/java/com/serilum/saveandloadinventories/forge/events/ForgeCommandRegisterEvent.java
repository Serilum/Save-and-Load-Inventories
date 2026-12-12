package com.serilum.saveandloadinventories.forge.events;

import com.mojang.brigadier.CommandDispatcher;
import com.serilum.saveandloadinventories.cmds.CommandDeleteinventory;
import com.serilum.saveandloadinventories.cmds.CommandListinventories;
import com.serilum.saveandloadinventories.cmds.CommandLoadinventory;
import com.serilum.saveandloadinventories.cmds.CommandSaveinventory;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

import java.lang.invoke.MethodHandles;

public class ForgeCommandRegisterEvent {
	public static void registerEventsInBus() {
		// BusGroup.DEFAULT.register(MethodHandles.lookup(), ForgeCommandRegisterEvent.class);

		RegisterCommandsEvent.BUS.addListener(ForgeCommandRegisterEvent::registerCommands);
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent e) {
		CommandDispatcher<CommandSourceStack> dispatcher = e.getDispatcher();

		CommandDeleteinventory.register(dispatcher);
		CommandListinventories.register(dispatcher);
		CommandLoadinventory.register(dispatcher);
		CommandSaveinventory.register(dispatcher);
	}
}
