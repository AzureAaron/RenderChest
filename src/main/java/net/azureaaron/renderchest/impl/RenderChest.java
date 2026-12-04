package net.azureaaron.renderchest.impl;

import net.azureaaron.renderchest.api.ChromaText;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.resources.Identifier;

public final class RenderChest implements ClientModInitializer {
	public static final String MOD_ID = "render-chest";

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(_ -> ChromaTextRenderer.tick());
		ClientLifecycleEvents.CLIENT_STARTED.register(_ -> ChromaText.initialize());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
