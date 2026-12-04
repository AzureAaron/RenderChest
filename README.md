# Render Chest

This is a rendering library that currently provides a custom glow feature that does not show through walls consisting of solid or cutout blocks, as well as animated chroma text.
The scope of the project may eventually expand to include my world rendering system found in Skyblocker and Aaron's Mod.

The name is a play on the "Render Pearl" name of Minecraft's own system with the chest part being fitting of a library.

## Getting Started

For the list of versions please see the [maven](https://maven.azureaaron.net/#/), for changelogs look at the commit history as that will best showcases the changes given this library covers more advanced modding concepts.

The library should be JiJ'd into mods using Loom's `include`, shading is highly frowned upon as it will increase the performance cost notably through additional compute/render passes being performed.

The documentation for each part of the API can be found in the respective classes.

## Chroma Text

Use `§z` or style text with `0xAA5500` (`#AA5500`) to enable chroma. The colour is a style trigger, not a string that Render Chest searches for.

Settings are global across mods. Register `ChromaInitCallback.EVENT` to load the initial config, and `ChromaConfigChangedCallback.EVENT` to observe updates. Defaults are disabled, size `100`, speed `4`, and saturation `0.75`; use `ChromaText.setConfig` to update them. Mods are responsible for persisting their own settings.

## Custom Glow

Register `CustomGlowCallback.EVENT` to choose an entity's ARGB glow colour:

```java
CustomGlowCallback.EVENT.register((entity, state) ->
		entity instanceof MyEntity ? 0xFFFFAA00 : GlowConstants.NO_GLOW);
```

Callbacks run in registration order; the first result other than `NO_GLOW` is used. Return `REMOVE_GLOW` to remove an existing glow. Custom glow does not show through solid or cutout blocks; vanilla glow remains visible through walls.

## Support

The library will only ever receive changes for the two absolute latest content drops for Minecraft. New features or significant changes may only target the latest Minecraft version due to the library being highly dependent on the game's internals.

Breaking changes to the API will only be made if necessary during ports to new Minecraft versions, the API will remain stable for a Minecraft version upon a stable release being provided for it. The current API design has been in use by myself for a long time and I don't expect it to need many changes.

This support guarantee will not be provided for the underlying implementation which may change at any time without notice. 

## Contributions

This project enforces a code formatting style via the Spotless and Checkstyle plugins, many common formatting issues can likely be fixed by simply running `./gradlew spotlessApply`. For any documentation or code please spell things according to Canadian English.

The work of porting to new Minecraft versions should be started by me so that I have a good understanding of how the rendering systems work since they are frequently evolving thus I need know how they work in order to maintain them.

## Licence

The project is available under the Apache 2.0 licence and I ask you to respect that. While it may not appear so, this project is the result of tens of hours poured into experimenting with the game's rendering system.
