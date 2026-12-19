# Nova Client (Fabric, Minecraft 26.1.x)

Modules: StorageESP, SpawnerFinder, AnchorESP (respawn anchors), Freecam.
Open ClickGUI: RIGHT SHIFT (in-world). Left-click = toggle, right-click = expand settings, drag headers.
Freecam hotkey: F6 (config: config/nova.json).

## Build
1. Open https://fabricmc.net/develop , pick the newest Minecraft, copy loader / loom / fabric-api versions into gradle.properties.
2. `./gradlew wrapper --gradle-version latest` (Java 25 required), then `./gradlew build`.
3. Jar: build/libs/nova-client-1.0.0.jar -> mods folder.

## If the build fails
Not compiled by the author. Likely spots, in order:
- render/EspRenderer.java (pipelines + render event)
- gui/Draw.java + ClickGui (GuiGraphics / Screen method names)
- mixin/CameraMixin.java (target method name)
Run `./gradlew genSources` and compare against the decompiled classes.
