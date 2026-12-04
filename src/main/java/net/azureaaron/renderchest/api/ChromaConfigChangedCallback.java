
package net.azureaaron.renderchest.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/// Callback that is fired whenever the global chroma configuration changes, including during initialization.
///
/// The supplied configuration is the new active configuration.
@FunctionalInterface
public interface ChromaConfigChangedCallback {
    Event<ChromaConfigChangedCallback> EVENT = EventFactory.create(ChromaConfigChangedCallback.class);

    /// Called after the global chroma configuration has been updated.
    ///
    /// @param config the new active configuration
    void onConfigChanged(ChromaConfig config);
}
