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

- 🌌 **Multi-Layer Mining Dimension (`Luna Refuge`)** — 4 vertical layers with smooth blended transition zones and 19 distinct blocks/ores:
  - **Moon Stone** (`0m–31m`) → **Moon Mantle** (`32m–63m`) → **Moon Core** (`64m–95m`) → **Rocc** (`96m–125m`)
- 🎲 **On-Exposure Ore Generation** — Underground blocks are `Unrevealed Rock` until exposed. Breaking blocks rolls newly exposed neighbors in real time using an order-independent RNG algorithm.
- ⚡ **Ionized & 🌌 Spectral Ore Variants** — Official REx tier multipliers (`1/110` down to `1/10` for Ionized, then `1/15` for Spectral). Variants persist in-world as blockstates with glowing luminance and electric/cosmic particle effects!
- 🕳️ **Dynamic Caves** — Organic 3D ellipsoidal caves carved in batch as you mine, boosted by **Cave Ore Luck** and **Cave Type Luck**:
  - **Normal Cave**, **❄️ Frozen Cave**, **💎 Geode Cave** (*Geode Crystal*), **🌈 Prismatic Cave** (`×2.75` variant chance), and ultra-rare **👑 Gilded Cave** (all-layer pool with `×2.5` luck + exclusive *Gilded Relic*).
- ⛏️ **5 Unbreakable Progression Pickaxes & Batch AoE Procs** — Featuring all 3 REx Luck stats (**Layer Luck**, **Cave Ore Luck**, **Cave Type Luck**):

| Tier | Pickaxe | Layer Luck | Cave Ore / Type | Passive Ability | Proc Rate |
| :---: | :--- | :---: | :---: | :--- | :---: |
| `0` | **Default Pickaxe** | `×1.0` | `×1.0 / ×1.0` | — | — |
| `1` | **Nostalgic Axe** | `×1.5` | `×1.3 / ×1.1` | 💥 `3×3×3` Cube Blast | `1 / 25` |
| `2` | **Nilaxe** | `×2.5` | `×2.0 / ×1.4` | ⚡ 8-Way Energy Rays (5 blocks) | `1 / 20` |
| `3` | **Celestial Striker** | `×4.5` | `×3.2 / ×2.0` | 🌟 Vertical Light Pillar (`3×14×3`) | `1 / 18` |
| `4` | **Singularity Breaker** | `×8.0` | `×5.5 / ×3.0` | 🌀 Void Implosion Sphere (`r=4`) | `1 / 15` |

- 🛡️ **Protected Ores & Disguised Chills** — `Exotic+` ores (*Ultranium*, *Astral Prism*, *Lunaris*, *Singularity*, *Gilded Relic*) and `Spectral` ores can never be destroyed accidentally by AoE blasts; they trigger *"A chill goes down your spine..."*, coordinates, and global announcements for `Exquisite+`.
- 🖥️ **In-Game Menu (`[G]`): Ore Encyclopedia & Pickaxe Forge** —
  - Browse all discovered ores with `All / Normal / ⚡ Ionized / 🌌 Spectral` filters and scrolling.
  - **List-based Pickaxe Crafting** directly from your persistent virtual ore inventory (no 3×3 crafting grid!).
  - **Pin Recipe** to track live ingredient progress on your HUD.
- 🌠 **Topbar Server Events & Automatic Mine Reset** —
  - Timed server events (**Meteor Shower**, **Ion Storm**, **Cave Surge**) with a live top-center countdown banner.
  - Persistent Mine Capacity tracker that automatically teleports players to spawn and regenerates excavated chunks at `100%`.

---

## 🎮 Controls & Commands

| Key / Command | Action |
| :--- | :--- |
| **`G`** | Open **Gregvregs RNG Menu** (Ore Encyclopedia & Pickaxe Forge) |
| **`H`** | Toggle the Mining HUD |
| `/rng resetmine` | *(OP)* Immediately reset *Luna Refuge* and teleport players to spawn |
| `/rng event <meteor_shower\|ion_storm\|cave_surge\|none>` | *(OP)* Trigger or clear a Topbar Server Event |
| `/rng cave <normal\|frozen\|geode\|prismatic\|gilded>` | *(OP)* Spawn a cave beneath you in *Luna Refuge* |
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
3. Launch Minecraft with your **Fabric 1.20.1** profile, create a new world, grab the **Lunar Teleporter** & **Default Pickaxe** from the **Gregvregs RNG** Creative tab, and press **`G`** once inside *Luna Refuge*!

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

- [x] Persistent **On-Exposure** mining, multi-layer transitions, **Ionized / Spectral** variants, **Protected Ores**
- [x] **Dynamic Caves** (Normal, Frozen, Geode, Prismatic, Gilded)
- [x] **Ore Encyclopedia GUI**, **Pickaxe Forge** (list-based crafting), and **Pin Recipe** HUD
- [x] **Topbar Server Events**, **Mine Reset**, and `/rng` admin commands
- [ ] **World 1 • Natura** (9 layers, new progression tier) & **Gears** (Clusterbombs, Coils, Ore Radar)
- [ ] **Ore Analyzer, Essence & Transformation Machine (Fusion)** + **Ore Placer** & **Player Trading**

---

## 📄 License

This project is licensed under the terms of the [LICENSE](LICENSE) file.
