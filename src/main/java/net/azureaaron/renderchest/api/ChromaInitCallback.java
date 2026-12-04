package net.azureaaron.renderchest.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/// Callback used to provide the initial global chroma configuration.
///
/// Register listeners before the client starts. When Render Chest initializes chroma, listeners are called in
/// registration order. Each listener receives the configuration returned by the previous listener, starting with
/// {@link ChromaConfig#DEFAULT}; the final returned configuration becomes active.
///
/// This event is intended for loading a mod's saved chroma settings into the shared configuration. Use
/// {@link ChromaConfigChangedCallback#EVENT} to observe when a configuration becomes active or changes afterward.
@FunctionalInterface
public interface ChromaInitCallback {
	Event<ChromaInitCallback> EVENT = EventFactory.create(ChromaInitCallback.class, EventFactory.Behavior.CHAIN);

	/// Returns the initial configuration to pass to the next listener.
	///
	/// @param current the default configuration or the value returned by the previous listener
	/// @return the configuration to pass to the next listener, or make active if this is the last listener
	ChromaConfig getConfig(ChromaConfig current);
}
