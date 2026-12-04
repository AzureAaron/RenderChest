package net.azureaaron.renderchest.impl;

import org.jspecify.annotations.Nullable;

import com.mojang.renderpearl.api.buffers.GpuBuffer;

public final class ChromaTextRenderer {
	private static long ticks = 0;
	private static @Nullable ChromaTextUniform uniform;

	private ChromaTextRenderer() {}

	public static void tick() {
		ticks++;
	}

	public static void update(float partialTicks) {
		uniform().update(ticks + partialTicks);
	}

	public static GpuBuffer uniformBuffer() {
		return uniform().buffer;
	}

	public static void close() {
		if (uniform != null) {
			uniform.close();
			uniform = null;
		}
	}

	private static ChromaTextUniform uniform() {
		if (uniform == null) {
			uniform = new ChromaTextUniform();
			uniform.update(ticks);
		}

		return uniform;
	}
}
