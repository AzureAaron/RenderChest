package net.azureaaron.renderchest.impl;

import java.nio.ByteBuffer;

import org.lwjgl.system.MemoryStack;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;

import net.azureaaron.renderchest.api.ChromaConfig;
import net.azureaaron.renderchest.api.ChromaText;

final class ChromaTextUniform implements AutoCloseable {
	private static final int SIZE = new Std140SizeCalculator()
			.putFloat()
			.putFloat()
			.putFloat()
			.putFloat()
			.get();

	final GpuBuffer buffer = RenderSystem.getDevice().createBuffer(
			() -> "Render Chest Chroma Text",
			GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_UNIFORM,
			SIZE
	);

	void update(float ticks) {
		if (!ChromaText.isEnabled()) {
			return;
		}
		try (MemoryStack stack = MemoryStack.stackPush()) {
			ChromaConfig config = ChromaText.getConfig();
			ByteBuffer data = Std140Builder.onStack(stack, SIZE)
					.putFloat(ticks)
					.putFloat(config.size())
					.putFloat(config.speed())
					.putFloat(config.saturation())
					.get();
			RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(), data);
		}
	}

	@Override
	public void close() {
		this.buffer.close();
	}
}
