package net.azureaaron.renderchest.mixins.aot;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

@Mixin(LevelRenderer.class)
class LevelRendererMixin {
	@Unique
	private FeatureRenderDispatcher.@Nullable PreparedFrame featureFrame;

	@ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;prepareFrame(Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;"))
	private FeatureRenderDispatcher.PreparedFrame renderChest$stealPreparedFrame(FeatureRenderDispatcher.PreparedFrame featureFrame) {
		this.featureFrame = featureFrame;

		return featureFrame;
	}

	@ModifyReturnValue(method = "frameHasAlwaysOnTopGizmos", at = @At("RETURN"))
	private boolean renderChest$runAlwaysOnTopPhaseWhenAnyFeatureIsAddedToIt(boolean original) {
		if (!original && this.featureFrame != null) {
			FeatureRenderDispatcherPreparedFrameAccessor accessor = (FeatureRenderDispatcherPreparedFrameAccessor) this.featureFrame;
			SubmitNodeStorage storage = Objects.requireNonNull(accessor.getSubmitNodeStorage());

			for (SubmitNodeCollection collection : storage.getSubmitsPerOrder().values()) {
				if (!accessor.getGroupsByPhase().getOrDefault(collection.alwaysOnTopGizmos, List.of()).isEmpty()) {
					return true;
				}
			}
		}

		return original;
	}

	@Inject(method = "render", at = @At("TAIL"))
	private void renderChest$stealPreparedFrame(CallbackInfo ci) {
		this.featureFrame = null;
	}
}
