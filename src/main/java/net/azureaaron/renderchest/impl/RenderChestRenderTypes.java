package net.azureaaron.renderchest.impl;

import java.util.function.Function;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class RenderChestRenderTypes {
	private static final Function<Identifier, RenderType> CHROMA_TEXT = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT)
					.setOitPipelines(RenderChestPipelines.OIT_CHROMA_TEXT)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.createRenderSetup()
	));
	private static final Function<Identifier, RenderType> CHROMA_TEXT_GREYSCALE = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text_greyscale",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT_GREYSCALE)
					.setOitPipelines(RenderChestPipelines.OIT_CHROMA_TEXT_GREYSCALE)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.createRenderSetup()
	));
	private static final Function<Identifier, RenderType> CHROMA_TEXT_POLYGON_OFFSET = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text_polygon_offset",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT_POLYGON_OFFSET)
					.setOitPipelines(RenderChestPipelines.OIT_CHROMA_TEXT_POLYGON_OFFSET)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.sortOnUpload()
					.createRenderSetup()
	));
	private static final Function<Identifier, RenderType> CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text_greyscale_polygon_offset",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET)
					.setOitPipelines(RenderChestPipelines.OIT_CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.sortOnUpload()
					.createRenderSetup()
	));
	private static final Function<Identifier, RenderType> CHROMA_TEXT_SEE_THROUGH = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text_see_through",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT_SEE_THROUGH)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.createRenderSetup()
	));
	private static final Function<Identifier, RenderType> CHROMA_TEXT_GREYSCALE_SEE_THROUGH = Util.memoize(texture -> RenderType.create(
			"render_chest_chroma_text_greyscale_see_through",
			RenderSetup.builder(RenderChestPipelines.CHROMA_TEXT_GREYSCALE_SEE_THROUGH)
					.withTexture("Sampler0", texture)
					.useLightmap()
					.sortOnUpload()
					.createRenderSetup()
	));

	private RenderChestRenderTypes() {}

	public static RenderType chromaText(Identifier texture, boolean greyscale) {
		return greyscale ? CHROMA_TEXT_GREYSCALE.apply(texture) : CHROMA_TEXT.apply(texture);
	}

	public static RenderType chromaTextPolygonOffset(Identifier texture, boolean greyscale) {
		return greyscale ? CHROMA_TEXT_GREYSCALE_POLYGON_OFFSET.apply(texture) : CHROMA_TEXT_POLYGON_OFFSET.apply(texture);
	}

	public static RenderType chromaTextSeeThrough(Identifier texture, boolean greyscale) {
		return greyscale ? CHROMA_TEXT_GREYSCALE_SEE_THROUGH.apply(texture) : CHROMA_TEXT_SEE_THROUGH.apply(texture);
	}
}
