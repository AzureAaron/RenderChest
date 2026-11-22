package net.azureaaron.renderchest.mixins;

import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.minecraft.client.renderer.rendertype.RenderSetup;

@Mixin(RenderSetup.class)
interface RenderSetupAccessor {
	@Accessor
	RenderPipeline getPipeline();

	@Accessor
	Map<String, RenderSetup.TextureBinding> getTextures();

	@Accessor
	@Nullable String getOutlineTextureName();

	@Accessor
	RenderSetup.OutlineProperty getOutlineProperty();
}
