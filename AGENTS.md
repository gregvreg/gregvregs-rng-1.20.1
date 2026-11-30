# Gregvregs RNG — Complete Project Context & Agent Instructions

## 1. Project Identity & Strict Rules
- **Project**: **Gregvregs RNG** (`gregvregs_rng`) — a **Minecraft 1.20.1 Fabric** mod (`Yarn 1.20.1+build.10`, `Fabric API 0.92.7+1.20.1`, `Java 17+`, `Gradle 9.3.0`, `Fabric Loom 1.15`).
- **Inspiration**: **REx: Reincarnated** (Roblox) — an infinite vertical RNG sandbox mining game with rarities scaling from `1/7` up to millions/billions, dynamic On-Exposure generation, Ionized/Spectral variants, themed caves, list-based pickaxe/gear crafting, and timed server events.
- **Repository**: `https://github.com/gregvreg/gregvregs-rng-1.20.1` (default branch: `master`).
- **Language Rule (STRICT)**: **100% English** for ALL code, comments, lang files (`en_us.json`), tooltips, GUI labels, chat/actionbar/HUD messages, `README.md`, and GitHub Release notes. (The user chats in French, so reply to the user in French if they speak French, while keeping 100% of project files & releases in English.)
- **Release Rule (STRICT)**: On every feature/fix milestone:
  1. Bump `mod_version` in `gradle.properties` (currently `1.3.0`).
  2. Verify `./gradlew build --no-daemon` succeeds with zero errors.
  3. Update `README.md` if new features/commands/items were added.
  4. Commit & push to `master`.
  5. Publish a GitHub Release (`gh release create vX.Y.Z --title "..." --notes "..."`).
  - Note: `.github/workflows/release.yml` automatically builds and attaches `gregvregs-rng-<version>.jar` to the GitHub Release Assets (with 3x retry for transient Maven Central 429s). `.github/workflows/build.yml` only triggers on `master` pushes and PRs (not tags) to avoid parallel Maven rate-limits.

---

## 2. Full REx: Reincarnated Design Reference (Long-Term Vision)
The mod aims to faithfully adapt **REx: Reincarnated** into Minecraft:

### Core Gameplay Loop
1. Mine vertically through depth-based **Layers** with smooth transition zones.
2. Dynamically reveal ores **On-Exposure** and uncover **Caves** containing dozens/hundreds of blocks.
3. Collect rare ores and their **⚡ Ionized** / **🌌 Spectral** variants in an infinite **Virtual Ore Inventory** (no 64-stack vanilla clutter).
4. Craft progressively stronger **Pickaxes** and **Gears** using list-based ore recipes (no 3×3 crafting grid) and **Pin Recipes** to the HUD.
5. Unlock new Worlds / Subworlds and hunt ultra-rare `Exotic+` → `Zenith` ores and **Topbar Server Event** exclusives.

### Worlds & Subworlds (Long-Term Roadmap)
- **Subworld 1 • Luna Refuge** *(IMPLEMENTED)*: 4 layers (`Moon Stone`, `Moon Mantle`, `Moon Core`, `Rocc`).
- **World 1 • Natura** *(PLANNED)*: 9 layers (`Stone`, `Basalt`, `Granite`, `Diorite`, `Obsidian`, `Marble`, `Mantle`, `Outer Core`, `Inner Core`).
- **World 2 • Caverna** *(PLANNED)*: 6 layers (`Slate`, `Permafrost`, `Shatterstone`, `Riftrock`, `Darkmatter`, `Void`).
- **World 0 • Digita** *(PLANNED)*: Cyber/digital theme (`Steel`, `Wireframe`, `Matricite`, `Glitch`, `Virus`, `Twilement`).
- **Subworld 2 • Farlight** *(PLANNED)*: Space theme (`Space Rock`, `Outer Space`, `Antimatter`, `Vacuum`, `???`).

### The 3 Luck Stats (Implemented on `LunaPickaxe`)
1. **Layer Luck**: reduces rarity of layer ores (`P = min(0.85, layerLuck / baseRarity)`).
2. **Cave Ore Luck**: reduces rarity of ores rolling inside caves.
3. **Cave Type Luck**: increases probability that a spawned cave is a special cave (`Frozen`, `Geode`, `Prismatic`, `Gilded`) instead of a `Normal Cave`.
- **Order-Independent Rolling**: Every eligible ore is rolled independently; if multiple ores succeed on the same block, the **rarest** (`highest baseRarity`) wins so common ores never overwrite rare rolls.

### Official REx Rarity Tiers & Ionized / Spectral Multipliers (`OreTier.java`)
- **Ionized Roll**: independent roll per non-Layer ore using the tier's official rarity.
- **Spectral Roll**: fixed `1 / 15` roll ONLY if the Ionized roll succeeds.

| Tier | Ionized Chance | Spectral (`×15`) | Protected Ore | Spawn Announcement |
| :--- | :---: | :---: | :---: | :---: |
| `Layer` | — | — | No | No |
| `Common` | `1 / 110` | `1 / 1,650` | No | No |
| `Uncommon` | `1 / 100` | `1 / 1,500` | No | No |
| `Rare` | `1 / 90` | `1 / 1,350` | No | No |
| `Master` | `1 / 80` | `1 / 1,200` | No | No |
| `Surreal` | `1 / 70` | `1 / 1,050` | No | No |
| `Mythic` | `1 / 60` | `1 / 900` | No | No |
| `Exotic` | `1 / 50` | `1 / 750` | **Yes** | **Yes** |
| `Exquisite` | `1 / 45` | `1 / 675` | **Yes** | **Yes** |
| `Transcendent` | `1 / 40` | `1 / 600` | **Yes** | **Yes** |
| `Enigmatic` | `1 / 30` | `1 / 450` | **Yes** | **Yes** |
| `Unfathomable` | `1 / 20` | `1 / 300` | **Yes** | **Yes (Unique)** |
| `Otherworldly` | `1 / 15` | `1 / 225` | **Yes** | **Yes (Unique)** |
| `Imaginary` | `1 / 15` | `1 / 225` | **Yes** | **Yes (Unique)** |
| `Zenith` | `1 / 10` | `1 / 150` | **Yes** | **Yes (Unique)** |

---

## 3. Strict Gameplay & UX Rules (Already Implemented — DO NOT BREAK!)

### A. Exotic+ Spawn Messages, Sounds & Effects
- **STRICTLY Tier-based (`Exotic+` ONLY)** via `OreTier.hasSpawnAnnouncement()`.
- **NEVER** trigger spawn messages, spawn sounds, or spawn particle spectacles for `Ionized` / `Spectral` variants of lower-tier ores (`Common` → `Mythic`)!
- **Top-Center 10-Second Bar (`HudOverlay.java`, `ModNetworking.SPAWN_BANNER_PACKET`)**:
  - Displays **ONLY** the mysterious **bold + italic (`§l§o`)** spawn message — **NEVER** show the ore name or coordinates!
  - Lasts exactly **10 seconds (`200` ticks)** with smooth fade-in/fade-out and a shrinking timer bar.
  - Shares the same top-center slot as **Topbar Server Events**, temporarily replacing the event display for 10s without cancelling the event.
  - Official REx messages:
    - **Exotic**: *"A chill goes down your spine..."*
    - **Exquisite**: *"Your heart skips a beat..."*
    - **Transcendent**: *"You hear a ringing in your ears..."*
    - **Enigmatic**: *"Your vision begins to blur..."*
    - **Unfathomable+**: Unique custom spawn message per ore (`OreDefinition.customSpawnMessage`).
- **Protected Ores**: `Exotic+` ores are NEVER destroyed accidentally by pickaxe AoE blasts; if an AoE hits an `unrevealed_rock` that rolls `Exotic+`, it reveals the ore intact and triggers its spawn effects/banner.

### B. Caves (`CaveGenerator.java` & `CaveType.java`)
- **Direction**: Caves MUST carve **in front of the player** along their look vector (`player.getRotationVec(1.0f)`) with a 2-block entrance doorway — NEVER centered on the player so the cave never swallows their mining tunnel!
- **Silent Discovery**: NO cave discovery sound! Only a clean actionbar message (`player.sendMessage(..., true)`).
- **Strict Cave Isolation**:
  - **Frozen Cave**: ONLY `frozen_ice` wall blocks + Frozen exclusives (`frostbite`, `glacier_heart`). ZERO normal layer ores!
  - **Geode Cave**: ONLY `geode_stone` wall blocks + Geode exclusives (`geode_crystal`, `amethyst_core`). ZERO normal layer ores!
  - **Prismatic Cave**: ONLY `prismatic_stone` wall blocks + Prismatic exclusives (`chroma_shard`, `prismara`, `geode_crystal`). ZERO normal layer ores!
  - **Gilded Cave**: `gilded_stone` wall blocks + Gilded exclusives (`gilded_relic`, `aurelia`) + cross-layer `Exotic+` ores at `2.5x` reduced rarity.
  - **Normal Cave**: uses the current layer's default block and normal layer ores.

### C. Performance & Persistence
- Underground of `Luna Refuge` (`Y = -511` to `Y = 61`, bedrock at `Y = -512`, surface `Moon Stone` at `Y = 62`) is filled with `gregvregs_rng:unrevealed_rock`.
- Batch AoE & Cave carving ALWAYS uses `world.setBlockState(pos, state, Block.NOTIFY_LISTENERS)` (never `world.breakBlock` in loops).
- Virtual ore inventory is stored per-player in `OreInventoryState` (`PersistentState` on Overworld) using `long` counters with keys `"ore_id"`, `"ore_id#ionized"`, `"ore_id#spectral"`, synced to clients once per break event via `ModNetworking.SYNC_ORES_PACKET`.
- `LunaSpawnGenerator` persists `spawnGenerated`, `mineExcavated`, and `touchedChunks` in `LunaWorldState` (`PersistentState` on `luna_refuge`) for automatic **Mine Reset** at `50,000` excavated blocks (or `/rng resetmine`).

---

## 4. Complete Current Content Roster (`v1.3.0` — 68 Blocks & 8 Pickaxes)

### Luna Refuge Dimension Layers (`MineLayer.java`, 573m total depth, 20m transition zones)
1. **Moon Stone (`0m–139m`, `Y=62..-77`)** — Base: `moon_stone`
   - Normal → Mythic: `garnet` (`1/7`), `lunarite` (`1/16`), `moon_iron` (`1/32`), `selenite` (`1/75`), `crater_opal` (`1/200`), `starlight_quartz` (`1/850`), `moonbeam_crystal` (`1/3,800`, Surreal), `silver_eclipse` (`1/12,000`, Mythic)
   - Exotic+: `ultranium` (`1/55,000`, Exotic), `selenic_halo` (`1/150,000`, Exquisite), `lunar_comet` (`1/380,000`, Transcendent), `crescent_monolith` (`1/480,000`, Transcendent), `pale_sovereign` (`1/1,100,000`, Enigmatic), `silent_apogee` (`1/1,450,000`, Enigmatic), **`moonfall_relic`** (`1/3,200,000`, **Unfathomable**: *"Silver dust suspends in mid-air as the pale moon fractures above the depths..."*)

2. **Moon Mantle (`140m–279m`, `Y=-78..-217`)** — Base: `moon_mantle`
   - Normal → Mythic: `moon_quartz` (`1/18`), `cobalt_dust` (`1/90`), `celestium` (`1/320`), `eclipse_shard` (`1/1,200`), `solaris` (`1/4,500`, Surreal), `lunar_amethyst` (`1/15,000`, Mythic)
   - Exotic+: `twilight_opal` (`1/65,000`, Exotic), `umbrium_star` (`1/175,000`, Exquisite), `mantle_pulsar` (`1/410,000`, Transcendent), `astral_conduit` (`1/520,000`, Transcendent), `eclipse_engine` (`1/1,200,000`, Enigmatic), `indigo_paradox` (`1/1,550,000`, Enigmatic), **`tectonic_aegis`** (`1/3,600,000`, **Unfathomable**: *"The mantle groans with ancient weight as radiant veins split the stone..."*)

3. **Moon Core (`280m–429m`, `Y=-218..-367`)** — Base: `moon_core`
   - Normal → Mythic: `magma_crystal` (`1/80`), `pyroclast` (`1/350`), `crimson_quartz` (`1/1,300`), `aetherium` (`1/4,200`, Surreal), `nebulite` (`1/14,000`, Mythic)
   - Exotic+: `solar_flare` (`1/70,000`, Exotic), `astral_prism` (`1/180,000`, Exquisite), `supernova` (`1/420,000`, Transcendent), `hyperion_core` (`1/540,000`, Transcendent), `corona_vortex` (`1/1,250,000`, Enigmatic), `crimson_quasar` (`1/1,600,000`, Enigmatic), **`helios_collapse`** (`1/3,800,000`, **Unfathomable**: *"A blinding furnace ignites beneath your feet as the core threatens to implode..."*)

4. **Rocc (`430m–573m`, `Y=-368..-511`)** — Base: `rocc`
   - Normal → Mythic: `dark_rocc_gem` (`1/240`), `abyssal_shard` (`1/1,500`), `void_crystal` (`1/5,000`, Surreal), `void_opal` (`1/18,000`, Mythic)
   - Exotic+: `chrono_crystal` (`1/85,000`, Exotic), `null_prism` (`1/210,000`, Exquisite), `lunaris` (`1/500,000`, Transcendent), `oblivion_spire` (`1/620,000`, Transcendent), `singularity` (`1/1,300,000`, Enigmatic), `void_sovereign` (`1/1,750,000`, Enigmatic), **`event_horizon`** (`1/4,000,000`, **Unfathomable**: *"Gravity folds inward as all surrounding light is devoured by the abyss..."*), **`zenith_core`** (`1/12,000,000`, **Zenith**: *"The fabric of the cosmos shatters in a blinding crescendo of eternal radiance..."*)

### Cave Base Blocks (4) & Cave Exclusives (8)
- **Frozen**: `frozen_ice` + `frostbite` (`1/180`, Uncommon), `glacier_heart` (`1/9,500`, Mythic)
- **Geode**: `geode_stone` + `geode_crystal` (`1/420`, Rare), `amethyst_core` (`1/3,200`, Surreal)
- **Prismatic**: `prismatic_stone` + `chroma_shard` (`1/1,400`, Master), `prismara` (`1/24,000`, Exotic)
- **Gilded**: `gilded_stone` + `gilded_relic` (`1/14,000`, Exotic), `aurelia` (`1/85,000`, Transcendent)

### Progression Pickaxes (`ModPickaxes.java`, Tier 0 → Tier 7, unbreakable)
0. `default_pickaxe` — Layer `×1.0`, Cave Ore `×1.0`, Cave Type `×1.0`, no AoE
1. `lunar_carver` — Layer `×1.4`, Cave Ore `×1.2`, Cave Type `×1.1`, `3×3` Cross Slash (`1/28`)
2. `nostalgic_axe` — Layer `×2.0`, Cave Ore `×1.6`, Cave Type `×1.25`, `3×3×3` Cube Blast (`1/25`)
3. `nilaxe` — Layer `×3.2`, Cave Ore `×2.4`, Cave Type `×1.6`, 8-Way Energy Rays (`1/20`)
4. `frostbite_maul` — Layer `×5.0`, Cave Ore `×3.6`, Cave Type `×2.1`, Ice Ring Nova `r=3` (`1/18`)
5. `celestial_striker` — Layer `×7.5`, Cave Ore `×5.0`, Cave Type `×2.8`, Vertical Light Pillar `3×14×3` (`1/16`)
6. `singularity_breaker` — Layer `×12.0`, Cave Ore `×7.5`, Cave Type `×3.8`, Void Implosion Sphere `r=4` (`1/14`)
7. `zenith_annihilator` — Layer `×20.0`, Cave Ore `×12.0`, Cave Type `×5.5`, Cosmic Supernova Sphere `r=5` (`1/12`)

---

## 5. Blockbench MCP & 3D Rare Ore Asset Integration Guide
The user has **Blockbench** with the **MCP plugin** running locally at `http://localhost:3000/bb-mcp` and optional working folder `C:/Projects/Rex mod/`.

### How 3D Models & Textures Plug Into This Mod
1. **Block Models**: `src/main/resources/assets/gregvregs_rng/models/block/<ore_id>.json` (standard Minecraft Java Block/Item JSON exported from Blockbench).
   - Note: Minecraft block models support elements from `[-16, -16, -16]` to `[32, 32, 32]` (i.e. extending up to 1 full block outside the `1×1×1` hitbox in every direction!) while the block's collision/outline hitbox stays a crisp `1×1×1` cube!
   - If a model uses transparency or non-full-cube geometry, register the block with `BlockRenderLayerMap.INSTANCE.putBlock(block, RenderLayer.getTranslucent())` (or `getCutout()`) in `GregvregsRngClient.java`, AND set `.nonOpaque()` on `FabricBlockSettings` in `ModBlocks.java` if you want adjacent rock faces to remain visible behind transparent crystal parts!
2. **Block Textures**: `src/main/resources/assets/gregvregs_rng/textures/block/<ore_id>.png` (16×16 or 32×32 PNG; animated `.png.mcmeta` is also natively supported by Minecraft!).
3. **Blockstates**: `src/main/resources/assets/gregvregs_rng/blockstates/<ore_id>.json` MUST define all 3 `variant` states:
   ```json
   {
     "variants": {
       "variant=normal":   { "model": "gregvregs_rng:block/<ore_id>" },
       "variant=ionized":  { "model": "gregvregs_rng:block/<ore_id>" },
       "variant=spectral": { "model": "gregvregs_rng:block/<ore_id>" }
     }
   }
   ```
4. **Pickaxe Mineable Tag**: EVERY mineable block MUST be listed in `src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json`, otherwise pickaxes will mine it at hand speed!
5. **Synergy with `RareOreBlockEntityRenderer`**:
   - All `Surreal+` and rare Cave Exclusive ores extend `RareOreBlock` and attach `RareOreBlockEntity`.
   - `RareOreBlockEntityRenderer` renders animated translucent glowing 3D shells, diamond halos, orbital energy rings, orbiting 3D shards, and vertical cosmic spires **on top of** the block's JSON model!
   - **Visual Style Guideline from User**:
     - `Exotic` blocks: clean, sleek, relatively simple with subtle glowing particles.
     - `Exquisite` / `Transcendent` / `Enigmatic`: progressively more intricate crystalline/geometric 3D silhouettes.
     - `Unfathomable` & `Zenith` (`moonfall_relic`, `tectonic_aegis`, `helios_collapse`, `event_horizon`, `zenith_core`): **truly dramatic and impressive** multi-part 3D centerpiece sculptures + orbital animations!

---

## 6. Codebase File Map

### Main (`src/main/java/name/modid/`)
- `GregvregsRng.java` — Mod entrypoint (`MOD_ID = "gregvregs_rng"`).
- `ModBlocks.java` — Registers `unrevealed_rock` + all 68 `RngOreBlock` / `RareOreBlock` blocks.
- `ModBlockEntities.java` & `RareOreBlockEntity.java` — BlockEntity for all 3D rare ores.
- `RngOreBlock.java` & `RareOreBlock.java` — `VARIANT` blockstate, dynamic luminance, tier-scaled ambient particles.
- `OreTier.java` & `OreVariant.java` — Tiers, official Ionized/Spectral multipliers, Universal Spawn Messages.
- `OreRegistry.java` — All 68 definitions, order-independent `rollLayerOre` / `rollCaveOre` / `rollVariant`.
- `MineLayer.java` — 4 Luna Refuge layers (`0–573m`) + 20m smooth transition blending.
- `CaveType.java` & `CaveGenerator.java` — 5 cave types, forward-carving noisy ellipsoid generator, strict cave isolation.
- `LunaPickaxe.java` & `ModPickaxes.java` — 8 unbreakable pickaxes (3 Luck stats + 7 AoE shapes) + list-based recipes.
- `ModItems.java` & `ItemTeleport.java` — Lunar Teleporter & Creative Tab (`Gregvregs RNG`).
- `RngMiningListener.java` — On-Exposure engine, batch AoE, Protected Ores, Exotic+ tier-only spawn FX & 10s banners.
- `OreInventoryState.java` — Persistent per-player `long` ore inventory (Normal/Ionized/Spectral) & crafting consumption.
- `LunaSpawnGenerator.java` — Persistent spawn placement, Mine Capacity (`50,000`), and full Mine Reset.
- `ServerEventManager.java` — Timed Topbar Server Events (`METEOR_SHOWER`, `ION_STORM`, `CAVE_SURGE`).
- `ModNetworking.java` — `SYNC_ORES_PACKET`, `SYNC_EVENT_PACKET`, `SPAWN_BANNER_PACKET`, `CRAFT_PICKAXE_PACKET`.
- `ModCommands.java` — `/rng resetmine`, `/rng event <type>`, `/rng cave <type>`, `/rng testspawn <ore_id>`, `/rng giveore <ore_id> <amount> [variant]`.

### Client (`src/client/java/name/modid/`)
- `GregvregsRngClient.java` — Client init & `RareOreBlockEntityRenderer` registration.
- `ClientOreCache.java` — Client cache for synced ores, active event, 10s spawn banner countdown, mine %, pinned recipe.
- `HudOverlay.java` — Unified top-center Spawn Bar / Event Bar, gradient Mining Panel with layer depth bar, WAILA Target Block Pill (with 3D block icon), Pinned Recipe Panel.
- `RngMenuScreen.java` — `[G]` GUI: Ore Encyclopedia (3D icons, variant filters, scroll) & Pickaxe Forge (3D icons, list crafting, Pin to HUD).
- `RareOreBlockEntityRenderer.java` — Oversized rotating translucent 3D crystal auras, halos, orbital rings, and shards.
- `ModKeybinds.java` — `[G]` Open Menu, `[H]` Toggle HUD.

---

## 7. Next Planned Features (Roadmap)
- **Blockbench 3D Models & Custom Textures** for `Exotic+` → `Zenith` ores (and pickaxes).
- **Gears System** (offhand/dedicated slots): Clusterbombs, Speed/Jump Coils, Ore Radar / Cave Locator, Event Manipulators.
- **World 1 • Natura** (new dimension with 9 layers, new progression pickaxes, new caves).
- **Ore Analyzer, Essence & Transformation Machine (Fusion)** + **Ore Placer** (museum/display) + **Player Trading** (Mythic+).
