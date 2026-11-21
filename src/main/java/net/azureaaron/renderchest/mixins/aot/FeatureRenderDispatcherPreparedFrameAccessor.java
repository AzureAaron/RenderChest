package net.azureaaron.renderchest.mixins.aot;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;

@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
interface FeatureRenderDispatcherPreparedFrameAccessor {
	@Accessor
	@Nullable
	SubmitNodeStorage getSubmitNodeStorage();

	@Accessor
	Map<FeatureRenderPhase<?>, List<?>> getGroupsByPhase();
}
