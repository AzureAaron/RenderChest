
package net.azureaaron.renderchest.api;

import java.util.Objects;

import org.jetbrains.annotations.ApiStatus;

/// Global settings for animated chroma text. Chroma text is selected with the {@code §z} formatting code or the
/// {@link #CHROMA_COLOUR} text colour.
///
/// Settings are shared between all consumers of RenderChest. Consumers are responsible for their own configuration
/// persistence.
public final class ChromaText {
	public static final int CHROMA_COLOUR = 0xAA5500;

	private static volatile ChromaConfig config = ChromaConfig.DEFAULT;
	private static volatile boolean initialized = false;

	private ChromaText() {}

	/// Checks whether chroma text has been initialized.
	public static boolean isInitialized() {
		return initialized;
	}

	/// Checks whether chroma text is enabled.
	///
	/// Returns {@code false} if chroma text has not been initialized.
	public static boolean isEnabled() {
		return initialized && config.enabled();
	}

	@ApiStatus.Internal
	public static void initialize() {
		config = Objects.requireNonNull(
				ChromaInitCallback.EVENT.invoker().getConfig(ChromaConfig.DEFAULT),
				"Initial chroma config must not be null"
		);
		initialized = true;

		ChromaConfigChangedCallback.EVENT.invoker().onConfigChanged(config);
	}

	/// Gets the currently active chroma configuration.
	///
	/// @throws IllegalStateException if chroma text has not been initialized
	public static ChromaConfig getConfig() {
		if (!initialized) {
			throw new IllegalStateException("ChromaText has not been initialized");
		}

		return config;
	}

	/// Replaces the global chroma configuration and notifies listeners.
	///
	/// @param config the new configuration
	/// @throws IllegalStateException if chroma text has not been initialized
	/// @throws NullPointerException if config is {@code null}
	public static void setConfig(ChromaConfig config) {
		if (!initialized) {
			throw new IllegalStateException("ChromaText has not been initialized");
		}

		ChromaText.config = Objects.requireNonNull(config, "config");
		ChromaConfigChangedCallback.EVENT.invoker().onConfigChanged(config);
	}
}
