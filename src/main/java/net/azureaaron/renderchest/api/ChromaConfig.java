package net.azureaaron.renderchest.api;

public record ChromaConfig(
		boolean enabled,
		int size,
		float speed,
		float saturation
) {
	public static final int MIN_SIZE = 1;
	public static final int MAX_SIZE = 200;

	public static final float MIN_SPEED = 1.0f;
	public static final float MAX_SPEED = 64.0f;

	public static final float MIN_SATURATION = 0.0f;
	public static final float MAX_SATURATION = 1.0f;

	public static final ChromaConfig DEFAULT =
			new ChromaConfig(false, 100, 4.0f, 0.75f);

	public ChromaConfig {
		if (size < MIN_SIZE || size > MAX_SIZE) {
			throw new IllegalArgumentException(
					"Chroma size must be between " + MIN_SIZE + " and " + MAX_SIZE
			);
		}

		if (!Float.isFinite(speed) || speed < MIN_SPEED || speed > MAX_SPEED) {
			throw new IllegalArgumentException(
					"Chroma speed must be between " + MIN_SPEED + " and " + MAX_SPEED
			);
		}

		if (!Float.isFinite(saturation) || saturation < MIN_SATURATION || saturation > MAX_SATURATION) {
			throw new IllegalArgumentException(
					"Chroma saturation must be between " + MIN_SATURATION + " and " + MAX_SATURATION
			);
		}
	}

	public ChromaConfig withSize(int size) {
		return new ChromaConfig(this.enabled, size, this.speed, this.saturation);
	}

	public ChromaConfig withSpeed(float speed) {
		return new ChromaConfig(this.enabled, this.size, speed, this.saturation);
	}

	public ChromaConfig withSaturation(float saturation) {
		return new ChromaConfig(this.enabled, this.size, this.speed, saturation);
	}

	public ChromaConfig withEnabled(boolean enabled) {
		return new ChromaConfig(enabled, this.size, this.speed, this.saturation);
	}
}
