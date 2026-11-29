package de.minescript_javaclass_loader;

import net.fabricmc.api.ClientModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MinescriptJavaclassLoader implements ClientModInitializer {
	public static final String MOD_ID = "minescript-javaclass-loader";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean includeModsInClassPath = true;

	@Override
	public void onInitializeClient() {
		LOGGER.debug("Initialized Minescript Javaclass Loader!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
