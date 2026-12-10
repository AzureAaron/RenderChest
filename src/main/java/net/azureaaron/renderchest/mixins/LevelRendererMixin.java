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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.azureaaron.renderchest.impl.OutlineDepthTextureManager;
import net.azureaaron.renderchest.impl.RenderChestPassLayouts;
import net.azureaaron.renderchest.impl.RenderChestPipelines;
import net.azureaaron.renderchest.impl.RenderStateKeys;
import net.azureaaron.renderchest.impl.injected.EntitySubmitMarker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.LevelRenderState;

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

	@WrapOperation(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
	private RenderPass renderChest$modifyRenderPassLayout(CommandEncoder commandEncoder, Supplier<String> label, RenderPassLayout layout, GpuTextureView colourTexture, Optional<Vector4fc> clearColour, @Nullable GpuTextureView depthTexture, OptionalDouble clearDepth, Operation<RenderPass> operation) {
		if (this.levelRenderState.getDataOrDefault(RenderStateKeys.FRAME_USES_CUSTOM_GLOW, false)) {
			GpuTextureView outlineDepthTexture = OutlineDepthTextureManager.INSTANCE.update();

			RenderPassDescriptor.Builder builder = RenderPassDescriptor.builder(label, RenderChestPassLayouts.MODIFIED_MAIN);

			// Main Colour Texture
			if (clearColour.isPresent()) {
				builder.withAttachment(colourTexture, clearColour.get());
			} else {
				builder.withAttachment(colourTexture);
			}

			// Main Depth Texture
			if (clearDepth.isPresent()) {
				builder.withAttachment(depthTexture, (float) clearDepth.getAsDouble());
			} else {
				builder.withAttachment(depthTexture);
			}

			// Outline Depth texture
			builder.withAttachmentDontLoad(outlineDepthTexture);

			return commandEncoder.createRenderPass(builder.build());
		}

		return operation.call(commandEncoder, label, layout, colourTexture, clearColour, depthTexture, clearDepth);
	}

	@Inject(method = "executeSolid", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/renderpearl/api/commands/RenderPass;Lcom/mojang/renderpearl/api/textures/GpuSampler;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;ZZ)V", shift = At.Shift.AFTER))
	private void renderChest$executeBlitDepthSubpass(CallbackInfo ci, @Local(name = "renderPass") RenderPass renderPass) {
		if (this.levelRenderState.getDataOrDefault(RenderStateKeys.FRAME_USES_CUSTOM_GLOW, false)) {
			renderPass.nextSubpass();
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderChestPipelines.BLIT_DEPTH_SUBPASS, renderPass.activeSubpass()));
			RenderSystem.bindDefaultUniforms(renderPass);
			renderPass.setUniform("DepthSampler", this.targets.main.get().getDepthTextureView());
			renderPass.draw(3, 1, 0, 0);
			renderPass.nextSubpass();
		}
	}

	@WrapOperation(method = "executeOutline", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;)Lcom/mojang/renderpearl/api/commands/RenderPass;"))
	private RenderPass renderChest$replaceOutlinePassClearColour(CommandEncoder commandEncoder, Supplier<String> label, RenderPassLayout layout, GpuTextureView colourTexture, Optional<Vector4fc> clearColour, Operation<RenderPass> operation) {
		if (this.levelRenderState.getDataOrDefault(RenderStateKeys.FRAME_USES_CUSTOM_GLOW, false)) {
			return commandEncoder.createRenderPass(label, RenderPassLayouts.COLOR_DEPTH, colourTexture, clearColour, OutlineDepthTextureManager.INSTANCE.textureView(), OptionalDouble.empty());
		}

		return operation.call(commandEncoder, label, layout, colourTexture, clearColour);
	}

	@Inject(method = "executeOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeOutline(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
	private void renderChest$executeCustomOutline(FeatureRenderDispatcher.PreparedFrame featureFrame, CallbackInfo ci, @Local(name = "renderPass") RenderPass renderPass) {
		featureFrame.renderChest$executeCustomOutline(renderPass);
	}
}
