package net.azureaaron.renderchest.mixins;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.azureaaron.renderchest.impl.ChromaTextRenderer;
import net.azureaaron.renderchest.impl.OutlineDepthTextureManager;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;

@Mixin(GameRenderer.class)
class GameRendererMixin {
	@Shadow
	@Final
	private GameRenderState gameRenderState;

	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlobalSettingsUniform;update(IIDJFILnet/minecraft/world/phys/Vec3;Z)V", shift = At.Shift.AFTER))
	private void renderChest$updateChromaUniform(CallbackInfo ci) {
		ChromaTextRenderer.update(this.gameRenderState.levelRenderState.worldPartialTicks);
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void renderChest$closeResources(CallbackInfo ci) {
		ChromaTextRenderer.close();
		OutlineDepthTextureManager.INSTANCE.close();
	}
}
