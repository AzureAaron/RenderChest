package net.azureaaron.renderchest.mixins;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.azureaaron.renderchest.impl.injected.IdentifiableGlyphRenderType;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.resources.Identifier;

@Mixin(GlyphRenderTypes.class)
class GlyphRenderTypesMixin implements IdentifiableGlyphRenderType {
	@Unique
	private @Nullable Identifier renderChest$glyphIdentifier;

	@ModifyReturnValue(method = { "createForGrayscaleTexture", "createForColorTexture" }, at = @At("RETURN"), require = 2)
	private static GlyphRenderTypes renderChest$attachIdentifier(GlyphRenderTypes original, @Local(name = "name") Identifier name) {
		((GlyphRenderTypesMixin) (Object) original).renderChest$glyphIdentifier = name;

		return original;
	}

	@Override
	public @Nullable Identifier renderChest$getGlyphIdentifier() {
		return this.renderChest$glyphIdentifier;
	}
}
