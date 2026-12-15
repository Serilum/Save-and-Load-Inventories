package com.serilum.saveandloadinventories.util;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.natamus.collective.functions.DataFunctions;
import com.natamus.collective.functions.ModSlotFunctions;
import com.natamus.collective.functions.PlayerFunctions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Util {
	private static final String dirPath = DataFunctions.getConfigDirectory() + File.separator + "saveandloadinventories";

	private static File getInventoryFile(String inventoryName) {
		File inventoryFile = new File(dirPath + File.separator + inventoryName + ".txt");
		if (inventoryFile.isFile()) {
			return inventoryFile;
		}

		for (String existingInventoryName : getInventoryNames()) {
			if (existingInventoryName.equalsIgnoreCase(inventoryName)) {
				return new File(dirPath + File.separator + existingInventoryName + ".txt");
			}
		}

		return inventoryFile;
	}

	public static boolean writeGearStringToFile(String inventoryName, String gearString) {
		File dir = new File(dirPath);
		dir.mkdirs();

		try {
			PrintWriter writer = new PrintWriter(getInventoryFile(inventoryName), StandardCharsets.UTF_8);
			writer.println(gearString);
			writer.close();
		} catch (Exception ignored) {
			return false;
		}

		return true;
	}

	public static String getGearStringFromFile(String inventoryName) {
		File file = getInventoryFile(inventoryName);
		if (!file.isFile()) {
			return "";
		}

		try {
			return Files.readString(file.toPath(), StandardCharsets.UTF_8);
		}
		catch (IOException ignored) { }

		return "";
	}

	public static boolean deleteInventoryFile(String inventoryName) {
		File file = getInventoryFile(inventoryName);
		return file.isFile() && file.delete();
	}

	public static List<String> getInventoryNames() {
		List<String> inventoryNames = new ArrayList<>();

		File[] inventoryFiles = new File(dirPath).listFiles();
		if (inventoryFiles == null) {
			return inventoryNames;
		}

		for (File inventoryFile : inventoryFiles) {
			String fileName = inventoryFile.getName();
			if (inventoryFile.isFile() && fileName.endsWith(".txt")) {
				inventoryNames.add(fileName.replaceFirst("\\.txt$", ""));
			}
		}

		Collections.sort(inventoryNames);
		return inventoryNames;
	}

	public static String getListOfInventories() {
		return String.join(", ", getInventoryNames());
	}

	public static CompletableFuture<Suggestions> suggestInventoryNames(SuggestionsBuilder builder) {
		for (String inventoryName : getInventoryNames()) {
			if (inventoryName.toLowerCase().startsWith(builder.getRemainingLowerCase())) {
				builder.suggest(inventoryName);
			}
		}

		return builder.buildFuture();
	}

	public static String getPlayerInventoryString(Player player) {
		String gearString = PlayerFunctions.getPlayerGearString(player);
		String modSlotGearString = ModSlotFunctions.getModSlotGearStringFromPlayer(player);
		if (modSlotGearString.isEmpty()) {
			return gearString;
		}

		return gearString + "\n" + modSlotGearString;
	}

	public static void setPlayerInventoryFromString(ServerPlayer serverPlayer, String inventoryString) {
		PlayerFunctions.setPlayerGearFromString(serverPlayer, ModSlotFunctions.getGearStringWithoutModSlots(inventoryString));
		ModSlotFunctions.setPlayerModSlotGearFromString(serverPlayer, ModSlotFunctions.getModSlotGearString(inventoryString));
	}
}
