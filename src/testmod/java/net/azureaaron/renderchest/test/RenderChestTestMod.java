package net.azureaaron.renderchest.test;

import java.awt.Color;

import net.azureaaron.renderchest.api.CustomGlowCallback;
import net.azureaaron.renderchest.api.GlowConstants;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.Mannequin;

public class RenderChestTestMod implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		CustomGlowCallback.EVENT.register((entity, _) ->
			switch (entity) {
				// Test model glow
				case Chicken chicken when chicken.isBaby() -> Color.YELLOW.getRGB();

				// Test item glow
				case ItemDisplay _ -> Color.RED.getRGB();

				// Test avatar glow (with enchanted armour)
				case Mannequin _ -> AbstractSignRenderer.BRIGHT_TEXT_COLORS.cyan();

				// Test changing vanilla glow
				case Pig pig when pig.isBaby() -> AbstractSignRenderer.BRIGHT_TEXT_COLORS.orange();

				// Test removing vanilla glow
				case Cow cow when cow.isBaby() -> GlowConstants.REMOVE_GLOW;

				default -> GlowConstants.NO_GLOW;
			}
		);
	}
}
