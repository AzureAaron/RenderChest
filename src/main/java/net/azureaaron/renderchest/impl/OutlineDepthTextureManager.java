package net.azureaaron.renderchest.impl;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.commands.RenderPassDescriptor;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

public final class OutlineDepthTextureManager implements AutoCloseable {
	public static final OutlineDepthTextureManager INSTANCE = new OutlineDepthTextureManager();
	private final Minecraft minecraft;
	private @Nullable GpuTexture texture;
	private @Nullable GpuTextureView textureView;

	private OutlineDepthTextureManager() {
		this.minecraft = Minecraft.getInstance();
	}

	public GpuTextureView textureView() {
		// It must have been initialized before this point so hard assert it to be non-null
		return Objects.requireNonNull(this.textureView);
	}

	public void update() {
		GpuDevice device = RenderSystem.getDevice();
		GpuTextureView mainDepthTexture = Objects.requireNonNull(this.minecraft.gameRenderer.mainRenderTarget().getDepthTextureView());
		int neededWidth = mainDepthTexture.getWidth(0);
		int neededHeight = mainDepthTexture.getHeight(0);

		// Update the texture if it needs resizing or creating
		if ((this.texture == null && this.textureView == null) || this.texture.getWidth(0) != neededWidth || this.texture.getHeight(0) != neededHeight) {
			// Close textures if they exist
			if (this.texture != null && this.textureView != null) {
				this.textureView.close();
				this.texture.close();
			}

			this.texture = device.createTexture("Render Chest Outline Depth Tex", GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST, GpuFormat.D32_FLOAT, neededWidth, neededHeight, 1, 1);
			this.textureView = device.createTextureView(this.texture);
		}

		// Blit the depth from the main depth texture (uses a blit pass since some drivers don't work with copyTextureToTexture)
		RenderPassDescriptor.Builder descriptor = RenderPassDescriptor.builder(() -> "Render Chest Outline Depth Blit", RenderPassLayouts.DEPTH_ONLY);
		descriptor.withAttachment(this.textureView, 0f);
		GpuSampler nearestSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);

		try (RenderPass renderPass = device.createCommandEncoder().createRenderPass(descriptor.build())) {
			renderPass.setUniform("InSampler", mainDepthTexture, nearestSampler);
			renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.INTEGRATE_DEPTH, renderPass.activeSubpass()));
			renderPass.draw(3, 1, 0, 0);
		}
	}

	@Override
	public void close() {
		if (this.texture != null && this.textureView != null) {
			this.texture.close();
			this.textureView.close();
		}
	}
}
