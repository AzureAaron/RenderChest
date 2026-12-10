package net.azureaaron.renderchest.impl;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;

import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

public final class RenderChestPipelines {
	private static final RenderPipeline.Snippet CUSTOM_OUTLINE_SNIPPET = RenderPipeline.builder()
			.withVertexShader(RenderChest.id("outline"))
			.withFragmentShader(RenderChest.id("outline"))
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			.buildSnippet();
	public static final RenderPipeline CUSTOM_OUTLINE_CULL = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET, CUSTOM_OUTLINE_SNIPPET)
			.withLocation(RenderChest.id("custom_outline_cull"))
			.build();
	public static final RenderPipeline CUSTOM_OUTLINE_NO_CULL = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET, CUSTOM_OUTLINE_SNIPPET)
			.withLocation(RenderChest.id("custom_outline_no_cull"))
			.withCull(false)
			.build();

	private static final BindGroupLayout DEPTH_SAMPLER = BindGroupLayout.builder()
			.withUniform("DepthSampler", UniformType.INPUT_ATTACHMENT)
			.build();
	public static final RenderPipeline BLIT_DEPTH_SUBPASS = RenderPipeline.builder()
			.withLocation(RenderChest.id("blit_depth_subpass"))
			.withVertexShader("core/screentriangle")
			.withFragmentShader(RenderChest.id("blit_depth_subpass"))
			.withBindGroupLayout(DEPTH_SAMPLER)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
			.build();

	private RenderChestPipelines() {}

	// TODO fix precompilation?
	public static void init() {}
}
