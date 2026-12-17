<p align="center">

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/68vNH93Yu2) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/barelybuildingwand/)
  <img src="branding/banners/banner.png" alt="Barely Building Wand" width="100%" />
</p>

# Barely Building Wand

A modern multi-loader remake of the classic Builders Wand for **Minecraft 1.21.1 – 26.4** (`Fabric`, `Forge`, `NeoForge`).

- **Wiki & Documentation**: [https://itmecasey.com/wiki/barelybuildingwand/](https://itmecasey.com/wiki/barelybuildingwand/)
- **Source & Issues**: [https://github.com/ItMeCasey/BarelyBuildingWand](https://github.com/ItMeCasey/BarelyBuildingWand)

## Features

- **4 Progressive Building Wand Tiers**:
  - **Stone Building Wand**: `9` max blocks, `131` durability
  - **Iron Building Wand**: `27` max blocks, `250` durability
  - **Diamond Building Wand**: `81` max blocks, `1561` durability
  - **Netherite Building Wand**: `256` max blocks, `2031` durability, fire-resistant
- **Block Swapper Wand** (`1561` durability):
  - `Shift+Right-Click` a block in-world to bind the replacement block
  - `Right-Click` to swap a `1x1`, `3x3`, `5x5`, or `7x7` area on the targeted face
  - Skips block entities (chests, furnaces, spawners) and unbreakable blocks
- **Lock Modes**: `No Lock`, `North-South`, `East-West`, `Horizontal`, `Vertical` (cycle with `V` or `Shift+Scroll`)
- **Wireframe Ghost Preview & HUD Overlay**: Live block outlines while aiming plus a compact top-left mode/target overlay
- **Inventory & Undo**: Pulls blocks from off-hand, main inventory, Shulker Boxes, and Bundles; 10-step per-player undo (`U`)

## Building from Source

```powershell
.\gradlew.bat :core:test buildCombinedJars
```

Combined universal JARs per loader are output to `build/libs/`.
