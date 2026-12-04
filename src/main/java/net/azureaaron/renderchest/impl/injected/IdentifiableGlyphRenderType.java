package net.azureaaron.renderchest.impl.injected;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;

public interface IdentifiableGlyphRenderType {
	default @Nullable Identifier renderChest$getGlyphIdentifier() {
		throw new UnsupportedOperationException("Implemented via Mixin");
	}
}
