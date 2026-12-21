Auto-registers the structures and biomes you find with Explorer's Compass, Nature's Compass, or Structure Compass as permanent Xaero's Minimap waypoints — no prompt, no edit screen, the waypoint just appears.

**Also available for [JourneyMap](https://www.curseforge.com/minecraft/mc-mods/compass-to-map) and [FTB Chunks](https://www.curseforge.com/minecraft/mc-mods/compass-to-map-ftb).**

Find a structure or biome with Explorer's Compass, Nature's Compass, or Structure Compass and you normally have to add the coordinates to Xaero's by hand. This addon does it silently, the instant you find it.

**Features**

- Auto-waypoints structures (Explorer's Compass, Structure Compass) and biomes (Nature's Compass), or any combination
- A brand-purple waypoint that doesn't clash with your other Xaero colours
- Operators get a clickable `/tp` suggestion in the discovery message; survival players just see the coordinates
- Duplicate-proof — re-discovering the same structure won't add a second waypoint
- No items, blocks, or textures, and it won't crash if Xaero's is absent (it has zero compile-time reference to Xaero's and reaches it by reflection that no-ops on absence or an API change)

**Config** (`config/compasstomapxaeros-common.toml`, or the Mod Settings GUI)

- `feature.enableStructure` / `feature.enableBiome` / `feature.enableStructureCompass` — toggle each compass
- `notification.notifyOnFound` — chat notification on discovery (waypoint registration is independent)

**Dependencies**

- At least one of [Explorer's Compass](https://www.curseforge.com/minecraft/mc-mods/explorers-compass), [Nature's Compass](https://www.curseforge.com/minecraft/mc-mods/natures-compass), or [Structure Compass](https://www.curseforge.com/minecraft/mc-mods/structure-compass) (supported on NeoForge 1.21.1 and Forge 1.20.1) — required for detection
- [Xaero's Minimap](https://www.curseforge.com/minecraft/mc-mods/xaeros-minimap) (client) — needed to create waypoints. [Xaero's World Map](https://www.curseforge.com/minecraft/mc-mods/xaeros-world-map) can be used alongside it, but World Map alone does not provide the waypoint integration
- Fabric only: [Forge Config API Port](https://www.curseforge.com/minecraft/mc-mods/forge-config-api-port)

For the JourneyMap version, see the sister mod Compass to Map.

Bugs and questions: comment on the CurseForge page, or DM @kuronami333 on X.

All Rights Reserved. Modpack inclusion is allowed without permission or credit. Source: https://github.com/KURONAMI333/compass-to-map-xaeros
