package net.azureaaron.renderchest.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.azureaaron.renderchest.api.ChromaText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringDecomposer;

@Mixin(StringDecomposer.class)
class StringDecomposerMixin {
	@Unique
	private static final TextColor RENDER_CHEST_CHROMA = TextColor.fromRgb(ChromaText.CHROMA_COLOUR);

	@ModifyExpressionValue(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z", at = @At(value = "INVOKE", target = "Ljava/lang/String;charAt(I)C", ordinal = 1))
	private static char renderChest$chromaFormattingCode(char code, @Local(name = "style") LocalRef<Style> style) {
		if (Character.toLowerCase(code) == 'z') {
			Style currentStyle = style.get();
			Style newStyle = new Style(RENDER_CHEST_CHROMA,
					currentStyle.getShadowColor(),
					false,
					false,
					false,
					false,
					false,
					currentStyle.getClickEvent(),
					currentStyle.getHoverEvent(),
					currentStyle.getInsertion(),
					currentStyle.getFont()
			);

			style.set(newStyle);
		}

		return code;
	}
}
