package net.azureaaron.renderchest.mixins;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.azureaaron.renderchest.impl.ChromaTextRenderables;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import net.minecraft.network.chat.Style;

@Mixin(BakedSheetGlyph.class)
abstract class BakedSheetGlyphMixin {
	@Shadow
	@Final
	private GlyphRenderTypes renderTypes;

	@WrapMethod(method = "createGlyph")
	private TextRenderable.Styled renderChest$wrapGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset, Operation<TextRenderable.Styled> original) {
		TextRenderable.Styled glyph = original.call(x, y, color, shadowColor, style, boldOffset, shadowOffset);

		return ChromaTextRenderables.wrapGlyph(glyph, this.renderTypes, color);
	}

	@WrapMethod(method = "createEffect")
	private TextRenderable renderChest$wrapEffect(float x0, float y0, float x1, float y1, float depth, int color, int shadowColor, float shadowOffset, Operation<TextRenderable> original) {
		TextRenderable effect = original.call(x0, y0, x1, y1, depth, color, shadowColor, shadowOffset);

		return ChromaTextRenderables.wrapEffect(effect, this.renderTypes, color);
	}
}
