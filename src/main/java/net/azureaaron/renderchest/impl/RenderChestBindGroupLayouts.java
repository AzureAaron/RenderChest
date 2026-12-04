package net.azureaaron.renderchest.impl;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;

final class RenderChestBindGroupLayouts {
	static final BindGroupLayout CHROMA = BindGroupLayout.builder()
			.withUniform("Chroma", UniformType.UNIFORM_BUFFER)
			.build();

	private RenderChestBindGroupLayouts() {}
}
