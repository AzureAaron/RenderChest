package net.azureaaron.renderchest.mixins;

import java.util.Map;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.RenderSetup;

@Mixin(RenderSetup.class)
interface RenderSetupAccessor {
	@Accessor
	Function<@Nullable OitStage, RenderPipeline> getPipelineProvider();

	@Accessor
	Map<String, RenderSetup.TextureBinding> getTextures();

	@Accessor
	@Nullable String getOutlineTextureName();

	@Accessor
	RenderSetup.OutlineProperty getOutlineProperty();
}
