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

- 🌌 **Deep 573m Multi-Layer Dimension (`Luna Refuge`)** — Extended vertical world (`Y = 62` down to `Y = -512`) with **4 deep layers**, smooth **20m transition zones**, and **68 unique blocks & ores** spanning `Common` → `Zenith` (`1/7` up to `1/12,000,000`):
  - **Moon Stone** (`0m–139m`) → **Moon Mantle** (`140m–279m`) → **Moon Core** (`280m–429m`) → **Rocc** (`430m–573m`)
  - Every layer features its **own unique ore roster** with **1 Exotic, 1 Exquisite, 2 Transcendent, 2 Enigmatic, and 1 Unfathomable** per layer (plus *Zenith Core* in *Rocc*)!
- ✨ **Custom 3D Sculpted `Exotic+` → `Zenith` Ores & Orbital Effects** — All **32 `Exotic` through `Zenith` ores** feature bespoke multi-part 3D Java Block models with custom 32×32 RGBA translucent crystal textures while keeping a crisp `1×1×1` hitbox:
  - **`Exotic`**: Sleek, luminous chamfered crystalline cubes with subtle orbiting shimmer rings
  - **`Exquisite` & `Transcendent`**: Intricate faceted prisms, monoliths, star crystals, and winged relics framed by rotating energy rings
  - **`Enigmatic`**: Complex cosmic artifacts, astrolabes, quasar jets, and vertical spires with orbiting crystal shards
  - **`Unfathomable` & `Zenith`** (*Moonfall Relic*, *Tectonic Aegis*, *Helios Collapse*, *Event Horizon*, *Zenith Core*): Massive centerpiece 3D sculptures extending beyond the `1×1×1` block bounds with translucent crystal auras, dual wide orbital rings, 6 orbiting 3D shards, and a towering cosmic beam!
- 🕳️ **Forward-Spawning Themed Caves** — Organic 3D ellipsoidal caves carve cleanly **in front of the player** (never swallowing your mining tunnel!) with silent discovery, dedicated cave wall blocks, and strict cave-exclusive pools:
  - **❄️ Frozen Cave** — `Frozen Ice` walls + exclusive *Frostbite* & *Glacier Heart*
  - **💎 Geode Cave** — `Geode Stone` walls + exclusive *Geode Crystal* & *Amethyst Core*
  - **🌈 Prismatic Cave** — `Prismatic Stone` walls (`×2.25` variant chance) + exclusive *Chroma Shard* & *Prismara*
  - **👑 Gilded Cave** — `Gilded Stone` walls (cross-layer `Exotic+` pool) + exclusive *Gilded Relic* & *Aurelia*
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

- 🖥️ **Polished In-Game Menu (`[G]`): Ore Encyclopedia & Pickaxe Forge** — 3D item icons, `All / Normal / ⚡ Ionized / 🌌 Spectral` filters, scrollbar, list-based crafting from your virtual ore inventory, and **Pin Recipes** to your live HUD.
- 🌠 **Topbar Server Events & Automatic Mine Reset** — Timed **Meteor Shower**, **Ion Storm**, and **Cave Surge** events, plus automatic Mine Reset at `100%` capacity.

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
