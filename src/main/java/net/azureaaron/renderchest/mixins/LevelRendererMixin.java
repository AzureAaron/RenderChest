package net.azureaaron.renderchest.mixins;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.azureaaron.renderchest.impl.OutlineDepthTextureManager;
import net.azureaaron.renderchest.impl.RenderStateKeys;
import net.azureaaron.renderchest.impl.injected.EntitySubmitMarker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.profiling.ProfilerFiller;

@Mixin(LevelRenderer.class)
class LevelRendererMixin implements EntitySubmitMarker {
	@Shadow
	@Final
	private LevelRenderState levelRenderState;
	@Shadow
	@Final
	private LevelTargetBundle targets;
	@Unique
	private @Nullable EntityRenderState currentStateBeingRendered = null;
	@Unique
	private @Nullable RenderPass newSolidPass = null;

	@Override
	public @Nullable EntityRenderState renderChest$getEntityStateBeingSubmitted() {
		return this.currentStateBeingRendered;
	}

	@Inject(method = "submitEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
	private void renderChest$markEntityStateBeingRendered(CallbackInfo ci, @Local(name = "state") EntityRenderState state) {
		this.currentStateBeingRendered = state;
	}

	@Inject(method = "submitEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V", shift = At.Shift.AFTER))
	private void renderChest$clearEntityStateBeingRendered(CallbackInfo ci) {
		this.currentStateBeingRendered = null;
	}

	@Inject(method = "submitFeatures",
			slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/SubmitNodeCollection;outline:Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;", opcode = Opcodes.GETFIELD)),
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/phase/SimpleFeatureRenderPhase;clear()V", ordinal = 0)
	)
	private void renderChest$clearCustomOutlineIfAllOutlinesDisabled(CallbackInfo ci, @Local(name = "collection") SubmitNodeCollection collection) {
		collection.renderChest$getCustomOutlinePhase().clear();
	}

	@Inject(method = "executeSolid", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;ZZ)V", shift = At.Shift.AFTER))
	private void renderChest$copyDepthForOutline(CallbackInfo ci, @Local(name = "featureFrame") FeatureRenderDispatcher.PreparedFrame featureFrame, @Local(name = "renderPass") LocalRef<RenderPass> solidPass, @Local(name = "profiler") ProfilerFiller profiler) {
		if (this.levelRenderState.getDataOrDefault(RenderStateKeys.FRAME_USES_CUSTOM_GLOW, false)) {
			// Close previous pass
			solidPass.get().close();
			profiler.popPush("renderChest$customOutline");

			CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
			RenderTarget mainTarget = this.targets.main.get();

			// Copy the depth just after solid and cutout chunk contents are rendered
			OutlineDepthTextureManager.INSTANCE.update();

			// Open a new the solid pass for the rest of the stuff
			this.newSolidPass = commandEncoder
					.createRenderPass(
							() -> "Solid #2",
							RenderPassLayouts.COLOR_DEPTH,
							mainTarget.getColorTextureView(),
							Optional.empty(),
							mainTarget.getDepthTextureView(),
							OptionalDouble.empty()
							);
			solidPass.set(this.newSolidPass);
		}
	}

	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeSolid(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;Z)V", shift = At.Shift.AFTER))
	private void renderChest$updateGlowDepthTexDepth(CallbackInfo ci, @Local(name = "renderPass") LocalRef<RenderPass> renderPass) {
		if (this.newSolidPass != null) {
			renderPass.set(this.newSolidPass);
		}
	}

	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V", shift = At.Shift.AFTER))
	private void renderChest$reseNewSolidPassField(CallbackInfo ci) {
		this.newSolidPass = null;
	}

	@WrapOperation(method = "executeOutline", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
	private RenderPass renderChest$addDepthToOutlinePass(CommandEncoder commandEncoder, Supplier<String> label, RenderPassLayout layout, GpuTextureView colorTexture, Optional<Vector4fc> clearColor, Operation<RenderPass> original) {
		if (this.levelRenderState.getDataOrDefault(RenderStateKeys.FRAME_USES_CUSTOM_GLOW, false)) {
			return commandEncoder.createRenderPass(label, RenderPassLayouts.COLOR_DEPTH, colorTexture, clearColor, OutlineDepthTextureManager.INSTANCE.textureView(), OptionalDouble.empty());
		}

		return original.call(commandEncoder, label, layout, colorTexture, clearColor);
	}

	@Inject(method = "executeOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeOutline(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
	private void renderChest$executeCustomOutline(FeatureRenderDispatcher.PreparedFrame featureFrame, CallbackInfo ci, @Local(name = "renderPass") RenderPass renderPass) {
		featureFrame.renderChest$executeCustomOutline(renderPass);
	}
}
