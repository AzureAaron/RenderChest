package net.azureaaron.renderchest.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;

import net.azureaaron.renderchest.impl.ChromaTextRenderer;

@Mixin(RenderSystem.class)
class RenderSystemMixin {
	@Inject(method = "bindDefaultUniforms", at = @At("TAIL"))
	private static void renderChest$bindChromaUniform(RenderPass pass, CallbackInfo ci) {
		pass.setUniform("Chroma", ChromaTextRenderer.uniformBuffer());
	}
}
