package net.azureaaron.renderchest.impl;

import java.util.Optional;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;

public final class RenderChestPipelines {
	private static final RenderPipeline.Snippet CHROMA_TEXT_SNIPPET = RenderPipeline.builder()
			.withVertexShader(RenderChest.id("core/chroma_text"))
			.withFragmentShader(RenderChest.id("core/chroma_text"))
			.withBindGroupLayout(RenderChestBindGroupLayouts.CHROMA)
			.buildSnippet();

	public static final RenderPipeline CHROMA_TEXT = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text"))
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.build());
	public static final OitPipelineSet OIT_CHROMA_TEXT = RenderPipelines.register(OitPipelineSet.builder("render_chest_chroma_text", RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET))
			.build());
	public static final RenderPipeline CHROMA_GUI_TEXT = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_gui_text"))
			.build());
	public static final RenderPipeline CHROMA_TEXT_GREYSCALE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text_greyscale"))
			.withShaderDefine("IS_GRAYSCALE")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.build());
	public static final OitPipelineSet OIT_CHROMA_TEXT_GREYSCALE = RenderPipelines.register(OitPipelineSet.builder("render_chest_chroma_text_grayscale", RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withShaderDefine("IS_GRAYSCALE"))
			.build());
	public static final RenderPipeline CHROMA_GUI_TEXT_GREYSCALE = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_gui_text_greyscale"))
			.withShaderDefine("IS_GRAYSCALE")
			.build());
	public static final RenderPipeline CHROMA_TEXT_POLYGON_OFFSET = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text_polygon_offset"))
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0f, 10.0f))
			.build());
	public static final OitPipelineSet OIT_CHROMA_TEXT_POLYGON_OFFSET = RenderPipelines.register(OitPipelineSet.builder("render_chest_chroma_text_polygon_offset", RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET))
			.build());
	public static final RenderPipeline CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text_greyscale_polygon_offset"))
			.withShaderDefine("IS_GRAYSCALE")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0f, 10.0f))
			.build());
	public static final OitPipelineSet OIT_CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET = RenderPipelines.register(OitPipelineSet.builder("render_chest_chroma_text_grayscale_polygon_offset", RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withShaderDefine("IS_GRAYSCALE"))
			.build());
	public static final RenderPipeline CHROMA_TEXT_SEE_THROUGH = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text_see_through"))
			.withShaderDefine("IS_SEE_THROUGH")
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withDepthStencilState(Optional.empty())
			.build());
	public static final RenderPipeline CHROMA_TEXT_GREYSCALE_SEE_THROUGH = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET, CHROMA_TEXT_SNIPPET)
			.withLocation(RenderChest.id("chroma_text_greyscale_see_through"))
			.withShaderDefine("IS_GRAYSCALE")
			.withShaderDefine("IS_SEE_THROUGH")
			.withColorTargetState(ColorTargetState.DEFAULT)
			.withDepthStencilState(Optional.empty())
			.build());

	private static final RenderPipeline.Snippet CUSTOM_OUTLINE_SNIPPET = RenderPipeline.builder()
			.withVertexShader(RenderChest.id("outline"))
			.withFragmentShader(RenderChest.id("outline"))
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
			.buildSnippet();
	public static final RenderPipeline CUSTOM_OUTLINE_CULL = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET, CUSTOM_OUTLINE_SNIPPET)
			.withLocation(RenderChest.id("custom_outline_cull"))
			.build());
	public static final RenderPipeline CUSTOM_OUTLINE_NO_CULL = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET, CUSTOM_OUTLINE_SNIPPET)
			.withLocation(RenderChest.id("custom_outline_no_cull"))
			.withCull(false)
			.build());

	private RenderChestPipelines() {}
}
