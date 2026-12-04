package net.azureaaron.renderchest.test;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;

public class RenderChestTestMod implements ClientModInitializer {
	public static final String MOD_ID = "render-chest-testmod";

	@Override
	public void onInitializeClient() {
		GlowTests.register();
		ChromaTextTests.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
