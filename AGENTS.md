# Gregvregs RNG — Project Context & Agent Instructions

## Overview
**Gregvregs RNG** is a **Minecraft 1.20.1 Fabric** mod (`gregvregs_rng`) inspired by **REx: Reincarnated** (Roblox).
- **Language rule**: **100% English** for all code, comments, lang files (`en_us.json`), chat/HUD messages, `README.md`, and GitHub Release notes.
- **Release rule**: On every feature/fix milestone, bump `mod_version` in `gradle.properties`, verify `./gradlew build`, commit & push to `master`, and publish a GitHub Release (`gh release create vX.Y.Z ...`). The `.github/workflows/release.yml` workflow automatically builds and attaches `gregvregs-rng-<version>.jar` to the release.

## Core Architecture & Design Rules

### 1. Mining & Dimension (`Luna Refuge`)
- Dimension depth: **`Y = 62` (surface `0m`) down to `Y = -511` (`573m`)**, bedrock at `Y = -512`.
- Underground is filled with `gregvregs_rng:unrevealed_rock`.
- **On-Exposure Generation** (`RngMiningListener.java`): mining a block (or triggering a pickaxe AoE) reveals newly exposed `unrevealed_rock` neighbors in real time using the player's **Layer Luck** with an order-independent RNG roll.
- **4 Layers** (`MineLayer.java`) with `20m` smooth transition zones, each with its **own completely unique ore roster** (including at least 1 Exotic, 1 Exquisite, 2 Transcendent, 2 Enigmatic, and 1 Unfathomable per layer, plus Zenith in Rocc):
  - `Moon Stone` (`0–139m`)
  - `Moon Mantle` (`140–279m`)
  - `Moon Core` (`280–429m`)
  - `Rocc` (`430–573m`)

### 2. Variants (`OreVariant.java` & `RngOreBlock.java`)
- `NORMAL`, `IONIZED`, `SPECTRAL` stored in-world via `RngOreBlock.VARIANT` blockstate property and per-player NBT (`OreInventoryState.java`: `"ore_id"`, `"ore_id#ionized"`, `"ore_id#spectral"`).
- Official REx multipliers (`OreTier.java`): Ionized `1/110` (Common) down to `1/10` (Zenith); Spectral is a fixed `1/15` roll after Ionized succeeds.

### 3. Exotic+ Spawn Messages, Sounds & FX (STRICT RULES)
- **ONLY `Exotic+` tiers** (`OreTier.hasSpawnAnnouncement()`) trigger spawn messages, spawn sounds, and spawn particle effects — **NEVER** triggered by `Ionized` / `Spectral` variants of lower-tier ores!
- **Top-Center 10-Second Spawn Bar** (`HudOverlay.java`, `ModNetworking.SPAWN_BANNER_PACKET`):
  - Displays **ONLY** the mysterious **bold + italic** spawn message (NO ore name, NO coordinates!) for 10 seconds (`200` ticks), temporarily replacing the Topbar Server Event without cancelling it:
    - **Exotic**: *"A chill goes down your spine..."*
    - **Exquisite**: *"Your heart skips a beat..."*
    - **Transcendent**: *"You hear a ringing in your ears..."*
    - **Enigmatic**: *"Your vision begins to blur..."*
    - **Unfathomable+**: Unique custom spawn message per ore (`OreDefinition.customSpawnMessage`).
- `Exotic+` ores are **Protected Ores** (never destroyed accidentally by AoE blasts).

### 4. Caves (`CaveType.java` & `CaveGenerator.java`)
- Caves carve **in front of the player** along their look vector (never swallowing the mining tunnel) with **no cave discovery sound**.
- Special caves (**Frozen**, **Geode**, **Prismatic**) spawn **strictly** their dedicated base wall block (`frozen_ice`, `geode_stone`, `prismatic_stone`) and their own **Cave Exclusive** ores (no normal layer ores!).
- **Gilded Cave** uses `gilded_stone` + Gilded exclusives + cross-layer `Exotic+` at `2.5x` reduced rarity.

### 5. 3D Rare Ore Rendering & Blockbench Assets
- Rare blocks (`Surreal+` and rare Cave Exclusives) use `RareOreBlock` + `RareOreBlockEntity` + `RareOreBlockEntityRenderer` (crisp `1x1x1` hitbox + oversized translucent glowing 3D shells, halos, orbital rings, and shards extending through adjacent blocks).
- Block models live in `src/main/resources/assets/gregvregs_rng/models/block/<ore_id>.json` and textures in `src/main/resources/assets/gregvregs_rng/textures/block/<ore_id>.png`.
- Note: every `RngOreBlock` has `variant=normal/ionized/spectral` in `blockstates/<ore_id>.json` and MUST be listed in `src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json`.
- **Visual design guideline**: `Exotic` blocks should be clean and sleek with subtle particles; `Unfathomable+` blocks should be dramatic and impressive!

### 6. Key Files
- Main entrypoint: `src/main/java/name/modid/GregvregsRng.java`
- Client entrypoint: `src/client/java/name/modid/GregvregsRngClient.java`
- Blocks & Ores: `ModBlocks.java`, `OreRegistry.java`, `OreTier.java`, `MineLayer.java`, `RareOreBlock.java`
- Pickaxes & Forge: `ModPickaxes.java`, `LunaPickaxe.java`, `RngMenuScreen.java`
- Mining & Caves: `RngMiningListener.java`, `CaveGenerator.java`, `CaveType.java`, `LunaSpawnGenerator.java`
- Persistence & Networking: `OreInventoryState.java`, `ModNetworking.java`, `ClientOreCache.java`
- HUD & 3D Renderer: `HudOverlay.java`, `RareOreBlockEntityRenderer.java`
- Events & Commands: `ServerEventManager.java`, `ModCommands.java` (`/rng resetmine|event|cave|testspawn|giveore`)
