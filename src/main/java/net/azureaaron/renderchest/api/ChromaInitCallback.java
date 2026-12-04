package net.azureaaron.renderchest.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@FunctionalInterface
public interface ChromaInitCallback {
    Event<ChromaInitCallback> EVENT = EventFactory.create(ChromaInitCallback.class, EventFactory.Behavior.CHAIN);

    ChromaConfig getConfig(ChromaConfig current);
}
