package net.azureaaron.renderchest.impl;

import org.joml.Matrix4fc;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.azureaaron.renderchest.api.ChromaText;
import net.azureaaron.renderchest.impl.injected.IdentifiableGlyphRenderType;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class ChromaTextRenderables {
	private ChromaTextRenderables() {}

	public static TextRenderable.Styled wrapGlyph(TextRenderable.Styled glyph, GlyphRenderTypes glyphRenderTypes, int color) {
		Identifier identifier = ((IdentifiableGlyphRenderType) (Object) glyphRenderTypes).renderChest$getGlyphIdentifier();

		return isChroma(color) && identifier != null ? new ChromaStyledGlyph(glyph, identifier) : glyph;
	}

	public static TextRenderable wrapEffect(TextRenderable effect, GlyphRenderTypes glyphRenderTypes, int color) {
		Identifier identifier = ((IdentifiableGlyphRenderType) (Object) glyphRenderTypes).renderChest$getGlyphIdentifier();

		return isChroma(color) && identifier != null ? new ChromaEffect(effect, identifier) : effect;
	}

	private static boolean isChroma(int color) {
		return ChromaText.isEnabled()
				&& ARGB.opaque(color) == (0xFF000000 | ChromaText.CHROMA_COLOUR);
	}

	private abstract static class ChromaRenderable implements TextRenderable {
		private final TextRenderable delegate;
		private final Identifier texture;

		private ChromaRenderable(TextRenderable delegate, Identifier texture) {
			this.delegate = delegate;
			this.texture = texture;
		}

		@Override
		public void render(Matrix4fc matrix, VertexConsumer consumer, int light, boolean outline) {
			this.delegate.render(matrix, consumer, light, outline);
		}

		@Override
		public RenderType renderType(Font.DisplayMode displayMode) {
			boolean greyscale = this.delegate.guiPipeline() == RenderPipelines.GUI_TEXT_GRAYSCALE;

			return switch (displayMode) {
				case NORMAL -> RenderChestRenderTypes.chromaText(this.texture, greyscale);
				case POLYGON_OFFSET -> RenderChestRenderTypes.chromaTextPolygonOffset(this.texture, greyscale);
				case SEE_THROUGH -> RenderChestRenderTypes.chromaTextSeeThrough(this.texture, greyscale);
			};
		}

		@Override
		public GpuTextureView textureView() {
			return this.delegate.textureView();
		}

		@Override
		public RenderPipeline guiPipeline() {
			boolean greyscale = this.delegate.guiPipeline() == RenderPipelines.GUI_TEXT_GRAYSCALE;

			return greyscale ? RenderChestPipelines.CHROMA_GUI_TEXT_GREYSCALE : RenderChestPipelines.CHROMA_GUI_TEXT;
		}

		@Override
		public float left() {
			return this.delegate.left();
		}

		@Override
		public float top() {
			return this.delegate.top();
		}

		@Override
		public float right() {
			return this.delegate.right();
		}

		@Override
		public float bottom() {
			return this.delegate.bottom();
		}
	}

	private static final class ChromaStyledGlyph extends ChromaRenderable implements TextRenderable.Styled {
		private final TextRenderable.Styled delegate;

		private ChromaStyledGlyph(TextRenderable.Styled delegate, Identifier texture) {
			super(delegate, texture);
			this.delegate = delegate;
		}

		@Override
		public Style style() {
			return this.delegate.style();
		}
	}

	private static final class ChromaEffect extends ChromaRenderable {
		private ChromaEffect(TextRenderable delegate, Identifier texture) {
			super(delegate, texture);
		}
	}
}
