# Compass to Map: Xaero's Edition

Auto-registers the structures and biomes you find with Explorer's Compass, Nature's Compass, and Structure Compass as permanent Xaero's Minimap waypoints — no prompt, no edit screen, the waypoint just appears.

Find a structure or biome with Explorer's Compass / Nature's Compass and you normally have to add the coordinates to Xaero's by hand. This addon does it silently, the instant you find it.

**Features**

- Auto-waypoints structures (Explorer's Compass and Structure Compass) and biomes (Nature's Compass), or any combination
- A brand-purple waypoint that doesn't clash with your other Xaero colours
- Operators get a clickable `/tp` suggestion in the discovery message; survival players just see the coordinates
- Duplicate-proof — re-discovering the same structure won't add a second waypoint
- No items, blocks, or textures, and it won't crash if Xaero's is absent (it has zero compile-time reference to Xaero's and reaches it by reflection that no-ops on absence or an API change)

**Config** (`config/compasstomapxaeros-common.toml`, or the Mod Settings GUI)

- `feature.enableStructure` / `feature.enableBiome` / `feature.enableStructureCompass` — toggle each compass
- `notification.notifyOnFound` — chat notification on discovery (waypoint registration is independent)

**Dependencies**

- At least one of [Explorer's Compass](https://modrinth.com/mod/explorers-compass), [Nature's Compass](https://modrinth.com/mod/natures-compass), or [Structure Compass](https://www.curseforge.com/minecraft/mc-mods/structure-compass) (NeoForge 1.21.1 / Forge 1.20.1) — required for detection
- [Xaero's Minimap](https://modrinth.com/mod/xaeros-minimap) (client) — needed to create waypoints. [Xaero's World Map](https://modrinth.com/mod/xaeros-world-map) can be used alongside it, but World Map alone does not provide the waypoint integration
- Fabric only: [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port)

For the JourneyMap version, see the sister mod Compass to Map.

All Rights Reserved. Modpack inclusion is allowed without permission or credit. Source: https://github.com/KURONAMI333/compass-to-map-xaeros

## Published builds

The table lists files attached to the public GitHub release; choose the file for your Minecraft version and loader.

| Minecraft | NeoForge | Forge | Fabric |
|---|:---:|:---:|:---:|
| 1.20.1 | — | Yes | Yes |
| 1.21.1 | Yes | Yes | Yes |
| 1.21.4 | Yes | — | Yes |
| 1.21.8 | Yes | — | Yes |
| 1.21.11 | Yes | — | Yes |
| 26.1.2 | Yes | — | Yes |
| 26.2 | Yes | — | Yes |

## Downloads and support

Downloads: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/compass-to-map-xaeros) · [GitHub Releases](https://github.com/KURONAMI333/compass-to-map-xaeros/releases/tag/v0.1.2).

For bugs and questions, comment on the [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/compass-to-map-xaeros) or DM [@kuronami333 on X](https://x.com/kuronami333).

[Source](https://github.com/KURONAMI333/compass-to-map-xaeros) · [License](LICENSE)

## Download filenames

From version 0.1.3, release files use `compass-to-map-xaero-<modversion>+<loader>-<minecraft>.jar`, for example `compass-to-map-xaero-0.1.3+neoforge-1.21.1.jar`.
