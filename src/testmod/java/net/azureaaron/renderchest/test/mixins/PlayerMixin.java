package net.azureaaron.renderchest.test.mixins;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.azureaaron.renderchest.api.ChromaText;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

@Mixin(Player.class)
abstract class PlayerMixin {
	@WrapMethod(method = "getDisplayName")
	private Component renderChest$colourSelfName(Operation<Component> original) {
		Component name = original.call();

		if ((Object) this == Minecraft.getInstance().player) {
			return Component.empty().append(name).withColor(ChromaText.CHROMA_COLOUR);
		}

		return name;
	}
}
