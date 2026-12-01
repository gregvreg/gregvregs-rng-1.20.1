<div align="center">

# ⛏️ Gregvregs RNG

**An infinite RNG sandbox mining mod for Minecraft 1.20.1 (Fabric), inspired by *REx: Reincarnated*.**

[![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A?style=for-the-badge&logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Mod Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=for-the-badge)](https://fabricmc.net/)
[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Latest Release](https://img.shields.io/github/v/release/gregvreg/gregvregs-rng-1.20.1?style=for-the-badge&color=9B59B6)](https://github.com/gregvreg/gregvregs-rng-1.20.1/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/gregvreg/gregvregs-rng-1.20.1/build.yml?style=for-the-badge&label=Build)](https://github.com/gregvreg/gregvregs-rng-1.20.1/actions)

</div>

---

## ✨ Features

- 🌍 **REx Portal & Multi-World Dimension System (`World 1 • Natura` + `Subworld 1 • Luna Refuge`)** — Right-click the **REx Portal** item to open the full **World Selection HUD** and travel between:
  - **🌳 World 1 • Natura** *(573m deep, 9 authentic REx layers: `Stone` → `Basalt` → `Granite` → `Diorite` → `Obsidian` → `Marble` → `Mantle` → `Outer Core` → `Inner Core`)* — Features a **colossal procedural Great World Tree spawn** with sweeping pale roots, dark cobblestone plaza, octagonal Gazebo, warm street lanterns, and a **golden-lit mine pit directly beneath the Great Tree**!
  - **🌙 Subworld 1 • Luna Refuge** *(573m deep, 4 layers: `Moon Stone` → `Moon Mantle` → `Moon Core` → `Rocc`)* — **102 unique blocks & ores total** spanning `Common` → `Imaginary` → `Zenith` (`1/7` up to `1/24,000,000`), culminating in **23 colossal `10×10`–`20×20` 3D spectacles**!
- ✨ **20 Colossal `10×10`–`20×20` 3D `Unfathomable+` Spectacles** — Inspired by iconic *REx: Reincarnated* ores while keeping a crisp `1×1×1` hitbox (`~10×10` for `Unfathomable`, `~15×15` for `Otherworldly`, `~18×18` for `Imaginary`, `~20×20` for `Zenith`):
  - **New REx-Inspired `Unfathomable` / `Otherworldly` / `Imaginary` Ores**: *Exdeus* (8-block Divine Sword of Light), *Retina* (7-block All-Seeing Crimson Cosmic Eye), *Chrysalis* (8-block Flapping Stained-Glass Butterfly), *Machina* (7-block Interlocking Golden Clockwork Gears), *Unstable Megacore* (6-Axis Reciprocating Meltdown Reactor), *Infinictrite* (8.5-block 3D `∞` Infinity Lemniscate Ribbon, `Imaginary`), *Fiction* (7-block Monochrome Glitching 4D Tesseract & Reality Pages, `Imaginary`), and *Geode Leviathan* (8-block Coiling Amethyst Serpent in Geode Caves)!
  - **Reworked Flagships**: *Celestial Pulsar*, *Emerald Arcana*, *Astral Galaxy*, *Chaotic Anomaly*, *Cryo Monarch* (giant 3D branched snowflake), *Chromatic Nexus* (twin inverted rainbow hourglass pyramids), *Sovereign Aurora*, *Moonfall Relic*, *Tectonic Aegis*, *Helios Collapse*, *Event Horizon*, and *Zenith Core*!
- 🕳️ **Forward-Spawning Themed Caves** — Organic 3D ellipsoidal caves carve cleanly **in front of the player** (never swallowing your mining tunnel!) with silent discovery, dedicated cave wall blocks, and strict cave-exclusive pools:
  - **❄️ Frozen Cave** — `Frozen Ice` walls + exclusive *Frostbite*, *Glacier Heart* & *Cryo Monarch* (`Unfathomable`)
  - **💎 Geode Cave** — `Geode Stone` walls + exclusive *Geode Crystal*, *Amethyst Core* & *Geode Leviathan* (`Otherworldly`)
  - **🌈 Prismatic Cave** — `Prismatic Stone` walls (`×2.25` variant chance) + exclusive *Chroma Shard*, *Prismara* & *Chromatic Nexus* (`Otherworldly`)
  - **👑 Gilded Cave** — `Gilded Stone` walls (cross-layer `Exotic+` pool) + exclusive *Gilded Relic*, *Aurelia* & *Sovereign Aurora* (`Otherworldly`)
- ⚡ **Ionized & 🌌 Spectral Ore Variants** — Official REx tier multipliers (`1/110` down to `1/10` for Ionized, plus `1/15` for Spectral), persisted in-world with glowing luminance and electric/cosmic particles.
- 🎇 **Authentic REx Exotic+ Spawn Messages, Sounds & 10-Second Top-Center Bar** — Spawn sounds, effects, and announcements trigger **strictly by Rarity Tier (`Exotic+` only, never by variants)** and display **only the mysterious bold-italic spawn message** (never revealing the ore name!) for 10 seconds in the unified top-center bar:
  - **Exotic**: *"A chill goes down your spine..."*
  - **Exquisite**: *"Your heart skips a beat..."*
  - **Transcendent**: *"You hear a ringing in your ears..."*
  - **Enigmatic**: *"Your vision begins to blur..."*
  - **Unfathomable+**: Unique custom spawn message per ore!
- 🔍 **WAILA-Style Target Block HUD** — Look at any block to instantly see its 3D icon, name, variant (`⚡ Ionized` / `🌌 Spectral`), tier, and rarity.
- ⛏️ **8 Unbreakable Progression Pickaxes (Tier 0 → Tier 7)**:

| Tier | Pickaxe | Layer Luck | Cave Ore / Type | Passive Ability | Proc Rate |
| :---: | :--- | :---: | :---: | :--- | :---: |
| `0` | **Default Pickaxe** | `×1.0` | `×1.0 / ×1.0` | — | — |
| `1` | **Lunar Carver** | `×1.4` | `×1.2 / ×1.1` | ✚ `3×3` Cross Slash | `1 / 28` |
| `2` | **Nostalgic Axe** | `×2.0` | `×1.6 / ×1.25` | 💥 `3×3×3` Cube Blast | `1 / 25` |
| `3` | **Nilaxe** | `×3.2` | `×2.4 / ×1.6` | ⚡ 8-Way Energy Rays (5 blocks) | `1 / 20` |
| `4` | **Frostbite Maul** | `×5.0` | `×3.6 / ×2.1` | ❄️ Ice Ring Nova (`r=3`) | `1 / 18` |
| `5` | **Celestial Striker** | `×7.5` | `×5.0 / ×2.8` | 🌟 Vertical Light Pillar (`3×14×3`) | `1 / 16` |
| `6` | **Singularity Breaker** | `×12.0` | `×7.5 / ×3.8` | 🌀 Void Implosion Sphere (`r=4`) | `1 / 14` |
| `7` | **Zenith Annihilator** | `×20.0` | `×12.0 / ×5.5` | ☄️ Cosmic Supernova Sphere (`r=5`) | `1 / 12` |
| `★` | **Creative Luck Pickaxe** *(Creative Only)* | `×500,000` | `×250,000 / ×50.0` | None *(Not craftable — for showcasing rare ores)* | — |

- 🖥️ **Polished In-Game Menu (`[G]`): Encyclopedia, Pickaxes, Items & Gears + Ore Placer** — Live `Discovered Ores (X/83)` counter, **Ore Placer** (click any discovered ore in the Encyclopedia to withdraw a placeable Trophy Block for your museum!), 3D item icons, `All / Normal / ⚡ Ionized / 🌌 Spectral` filters, scrollable **`Items & Gears`** tab with `Craft x1` / `Craft x5`, and **Pin Recipes**:
  - **Passive & Reusable Gears** *(carry in hotbar or offhand in Luna Refuge)*: **Hyper Speed Coil** (`Speed II` + `Haste I`), **Lunar Gravity Coil** (`Jump Boost III`), **Exotic+ Ore Radar** (`24m` radar ping + glowing guide trail), and **Singularity Magnet** (`+25%` Layer & Variant Luck).
  - **Craftable Utility Consumables**: **Surface Recall**, **Depth Warp Core** *(warp directly down to Moon Mantle → Moon Core → Rocc)*, **Cluster Bomb** (`r=4`), **Hypernova Bomb** (`r=7`), **Cave Locator**, **Cosmic Luck Elixir** (`×2.0` Luck for 3m), and **Event Catalyst**.
- 🏃 **Luna Refuge Mining QoL & Milestones** — Automatic **1-block player height** inside *Luna Refuge* for effortless `1×1` tunneling, **automatic ambient Night Vision**, **No Fall Damage**, **auto-saturation**, **Rarity-Priority Spawn Banners**, active Gear HUD badges, and **Mining Milestones** (`100` → `100,000` blocks mined!).
- 🌠 **5 Topbar Server Events & Automatic Mine Reset** — Timed **Meteor Shower**, **Ion Storm**, **Cave Surge**, **Cosmic Eclipse** (`×3.0` Layer & `×2.0` Cave Luck), and **Prismatic Bloom** (`×4.0` Variant Chance & `×1.5` Layer Luck), plus automatic Mine Reset at `100%` capacity.

---

## 🎮 Controls & Commands

| Key / Command | Action |
| :--- | :--- |
| **`G`** | Open **Gregvregs RNG Menu** (Ore Encyclopedia & Pickaxe Forge) |
| **`H`** | Toggle the Mining HUD |
| `/rng resetmine` | *(OP)* Immediately reset *Luna Refuge* and teleport players to spawn |
| `/rng event <meteor_shower\|ion_storm\|cave_surge\|none>` | *(OP)* Trigger or clear a Topbar Server Event |
| `/rng cave <normal\|frozen\|geode\|prismatic\|gilded>` | *(OP)* Spawn a themed cave beneath you in *Luna Refuge* |
| `/rng testspawn <ore_id>` | *(OP)* Preview any `Exotic+` ore's spawn sound, particles, and 10s top-center banner |
| `/rng giveore <ore_id> <amount> [normal\|ionized\|spectral]` | *(OP)* Grant ores directly into your virtual inventory |

---

## 🚀 Installation & Quick Start

### Requirements
1. **Minecraft `1.20.1`**
2. **Fabric Loader** `>= 0.14.21` — [Download Fabric Installer](https://fabricmc.net/use/installer/)
3. **Fabric API** for `1.20.1` — [Download on Modrinth](https://modrinth.com/mod/fabric-api/versions?g=1.20.1)

### Install
1. Open the [**Releases**](https://github.com/gregvreg/gregvregs-rng-1.20.1/releases) page and download `gregvregs-rng-<version>.jar` *(do not download `-sources.jar`)*.
2. Drop both `gregvregs-rng-<version>.jar` and `fabric-api-...jar` into your `mods/` folder:
   - **Windows:** `%appdata%\.minecraft\mods`
   - **macOS:** `~/Library/Application Support/minecraft/mods`
   - **Linux:** `~/.minecraft/mods`
3. Launch Minecraft with your **Fabric 1.20.1** profile and **create a new world** (required for the new 573m deep *Luna Refuge* dimension!).

---

## 🛠️ Building from Source

```bash
git clone https://github.com/gregvreg/gregvregs-rng-1.20.1.git
cd gregvregs-rng-1.20.1
./gradlew build
```

The playable mod JAR is output to `build/libs/gregvregs-rng-<version>.jar`.

---

## 🗺️ Roadmap

- [x] Deep 573m **Luna Refuge**, 68 blocks, **custom 3D sculpted `Exotic+` → `Zenith` ores** with 32×32 translucent crystal textures, **Ionized / Spectral** variants, escalating spawn FX & **10s Top-Center Spawn Bar**
- [x] **Themed Caves** with dedicated wall blocks & exclusives, **WAILA target HUD**, **8-tier Pickaxe Forge**, **Topbar Events**, **Mine Reset**
- [ ] **World 1 • Natura** (9 layers, new dimension & progression tree) & **Gears** (Clusterbombs, Coils, Ore Radar)
- [ ] **Ore Analyzer, Essence & Transformation Machine (Fusion)** + **Ore Placer** & **Player Trading**

---

## 📄 License

This project is licensed under the terms of the [LICENSE](LICENSE) file.
