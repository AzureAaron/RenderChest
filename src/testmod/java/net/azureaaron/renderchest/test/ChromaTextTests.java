package net.azureaaron.renderchest.test;

import static com.mojang.brigadier.arguments.BoolArgumentType.bool;
import static com.mojang.brigadier.arguments.BoolArgumentType.getBool;
import static com.mojang.brigadier.arguments.FloatArgumentType.floatArg;
import static com.mojang.brigadier.arguments.FloatArgumentType.getFloat;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import java.util.function.UnaryOperator;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;

import net.azureaaron.renderchest.api.ChromaConfig;
import net.azureaaron.renderchest.api.ChromaConfigChangedCallback;
import net.azureaaron.renderchest.api.ChromaInitCallback;
import net.azureaaron.renderchest.api.ChromaText;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;

final class ChromaTextTests {
	private ChromaTextTests() {}

	static void register() {
		ChromaInitCallback.EVENT.register(config -> config.withEnabled(true));
		ChromaConfigChangedCallback.EVENT.register(config -> {
			var player = Minecraft.getInstance().player;

			if (player != null) {
				player.sendSystemMessage(
						Component.literal("UPDATE: " + formatConfig(config))
				);
			}
		});
		ClientCommandRegistrationCallback.EVENT.register(ChromaTextTests::registerCommand);
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.SLEEP,
				RenderChestTestMod.id("chroma_text"),
				(graphics, _) -> {
					var font = Minecraft.getInstance().font;

					graphics.text(font, Component.literal("§zLegacy §zformatting"), 10, 10, -1);
					graphics.text(font, Component.literal("Hex #AA5500").withColor(ChromaText.CHROMA_COLOUR), 10, 10 + font.lineHeight, -1);
				}
		);
	}

	private static void registerCommand(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
		dispatcher.register(literal("renderchestchroma")
				.executes(context -> showSettings(context.getSource()))
				.then(literal("enabled")
						.then(argument("value", bool())
								.executes(context -> setEnabled(getBool(context, "value")))))
				.then(literal("size")
						.then(argument("value", integer(ChromaConfig.MIN_SIZE, ChromaConfig.MAX_SIZE))
								.executes(context -> setSize(getInteger(context, "value")))))
				.then(literal("speed")
						.then(argument("value", floatArg(ChromaConfig.MIN_SPEED, ChromaConfig.MAX_SPEED))
								.executes(context -> setSpeed(getFloat(context, "value")))))
				.then(literal("saturation")
						.then(argument("value", floatArg(ChromaConfig.MIN_SATURATION, ChromaConfig.MAX_SATURATION))
								.executes(context -> setSaturation(getFloat(context, "value"))))));
	}

	private static int showSettings(FabricClientCommandSource source) {
		ChromaConfig config = ChromaText.getConfig();
		source.sendFeedback(Component.literal(formatConfig(config)));

		return Command.SINGLE_SUCCESS;
	}

	private static String formatConfig(ChromaConfig config) {
		return "enabled: " + config.enabled()
				+ ", size: " + config.size()
				+ ", speed: " + config.speed()
				+ ", saturation: " + config.saturation();
	}

	private static int setEnabled(boolean value) {
		updateConfig(config -> config.withEnabled(value));
		return Command.SINGLE_SUCCESS;
	}

	private static int setSize(int value) {
		updateConfig(config -> config.withSize(value));
		return Command.SINGLE_SUCCESS;
	}

	private static int setSpeed(float value) {
		updateConfig(config -> config.withSpeed(value));
		return Command.SINGLE_SUCCESS;
	}

	private static int setSaturation(float value) {
		updateConfig(config -> config.withSaturation(value));
		return Command.SINGLE_SUCCESS;
	}

	private static void updateConfig(UnaryOperator<ChromaConfig> configSupplier) {
		ChromaText.setConfig(configSupplier.apply(ChromaText.getConfig()));
	}
}
