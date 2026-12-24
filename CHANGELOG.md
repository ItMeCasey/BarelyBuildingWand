# Changelog

## 2026.12.5 (fabric-1.21.1, fabric-26.1.2, fabric-26.2, fabric-26.3, fabric-26.4, forge-1.21.1, forge-26.1.2, forge-26.2, forge-26.3, forge-26.4)

- Fixed: on Forge 26.1.2, 26.2, 26.3 and 26.4, the mod removed Minecraft's own outline around the block you look at.
- Fixed: on Fabric, the mod logged a mixin configuration error at startup.
- Fixed: on Forge 1.21.1, the preview was drawn in the wrong place when you looked around.
- On Forge, replaced calls that Forge has deprecated.

## 2026.12.4

- Fixed: on Forge 26.1.2, 26.2, 26.3 and 26.4, Forge's strict event checks rejected the creative tab handler and a dedicated server did not start.

## 2026.12.3

- Fixed: on Forge 26.1.2, 26.2, 26.3 and 26.4, a dedicated server crashed while loading the mod.

## 2026.12.2

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.

## 2026.12.1
- Initial release of **Barely Building Wand** for Minecraft `1.21.1`, `26.1.2`, `26.2`, `26.3`, and `26.4` (`Fabric`, `Forge`, `NeoForge`).
- Added 4 progressive Building Wand tiers: Stone (`9` blocks), Iron (`27`), Diamond (`81`), and fire-resistant Netherite (`256`).
- Added Block Swapper Wand with `Shift+Right-Click` block binding, `1x1`/`3x3`/`5x5`/`7x7` areas, and block-entity/unbreakable safety filtering.
- Added directional lock modes (`V` / `Shift+Scroll`), wireframe ghost block previews, compact HUD overlay, Shulker Box & Bundle inventory pulling, and 10-step Undo (`U`).
