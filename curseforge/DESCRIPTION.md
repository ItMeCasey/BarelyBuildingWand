![Barely Building Wand](https://raw.githubusercontent.com/ItMeCasey/BarelyBuildingWand/main/branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/68vNH93Yu2) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/barelybuildingwand/)

A modern multi-loader remake of the classic **Builders Wand** for **Minecraft 1.21.1 – 26.4** (`Fabric`, `Forge`, `NeoForge`).

- **Wiki & Documentation**: [https://itmecasey.com/wiki/barelybuildingwand/](https://itmecasey.com/wiki/barelybuildingwand/)
- **Source & Issues**: [https://github.com/ItMeCasey/BarelyBuildingWand](https://github.com/ItMeCasey/BarelyBuildingWand)

---

![Wand Tiers](https://raw.githubusercontent.com/ItMeCasey/BarelyBuildingWand/main/branding/banners/h_wands.png)

Four progressive tiers of Building Wands, each with higher placement range and vanilla tool durability:

| Wand | Max Blocks | Durability | Crafting |
| --- | --- | --- | --- |
| **Stone Building Wand** | `9` | `131` | Diagonal `2 Sticks + Stone` |
| **Iron Building Wand** | `27` | `250` | Diagonal `2 Sticks + Iron Ingot` |
| **Diamond Building Wand** | `81` | `1561` | Diagonal `2 Sticks + Diamond` |
| **Netherite Building Wand** | `256` | `2031` | Smithing Table (`Diamond Wand + Netherite Ingot`) |

- Consumes `1` durability per block placed.
- Anvil repairable with its tier material and enchantable with **Unbreaking** and **Mending**.
- Netherite Building Wand is fire-resistant.

---

![Block Swapper](https://raw.githubusercontent.com/ItMeCasey/BarelyBuildingWand/main/branding/banners/h_swapper.png)

- **Block Swapper Wand** (`1561` durability): Crafted with `2 Sticks + Diamond + Ender Pearl`.
- **Bind**: `Shift + Right-Click` any block in-world to set it as the replacement block.
- **Swap**: `Right-Click` a block face to replace blocks in a `1x1`, `3x3`, `5x5`, or `7x7` area.
- **Safety**: Automatically skips block entities (chests, furnaces, spawners) and unbreakable blocks (bedrock, barriers), and returns survival drops to your inventory.

---

![Controls & Undo](https://raw.githubusercontent.com/ItMeCasey/BarelyBuildingWand/main/branding/banners/h_controls.png)

- **Cycle Mode / Area**: Press `V` or hold `Shift + Scroll` while holding a wand:
  - Building Wands cycle **No Lock**, **North-South**, **East-West**, **Horizontal**, and **Vertical**.
  - Block Swapper Wand cycles **1x1**, **3x3**, **5x5**, and **7x7**.
- **Wireframe Ghost Preview & HUD**: Aiming at a block highlights exact target positions with a crisp wireframe outline, paired with a compact top-left HUD showing your active mode and bound block.
- **Shulker & Bundle Pulling**: Pulls building and replacement blocks from your off-hand, main inventory, Shulker Boxes, and Bundles.
- **10-Step Undo**: Press `U` to revert up to 10 recent wand placements or swaps (only reverts unchanged blocks; restores/consumes inventory items without refunding durability).

---

![Loaders & Versions](https://raw.githubusercontent.com/ItMeCasey/BarelyBuildingWand/main/branding/banners/h_loaders.png)

- Single universal JAR per loader covering **Minecraft 1.21.1, 26.1.2, 26.2, 26.3, and 26.4** on **Fabric**, **Forge**, and **NeoForge**.
- Configurable ranges, durabilities, undo depth, and HUD toggle in `config/barelybuildingwand.json`.
