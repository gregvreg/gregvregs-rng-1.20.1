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

- 🌌 **Custom Mining Dimension (`Luna Refuge`)** — Dedicated vertical mining dimension with a one-time generated spawn platform (`PersistentState`) and an underground filled with `Unrevealed Rock`.
- 🎲 **On-Exposure Ore Generation** — Underground blocks do not exist as ores until exposed. Breaking a block rolls all newly exposed neighbors in real time using your pickaxe's **Layer Luck** with an order-independent RNG algorithm.
- ⛏️ **Custom Unbreakable Pickaxes & Batch AoE Procs** — High-speed pickaxes with custom tooltips, passive AoE abilities, and lag-free batch block clearing:

| Pickaxe | Layer Luck | Passive Ability | Proc Rate |
| :--- | :---: | :--- | :---: |
| **Default Pickaxe** | `×1.0` | — | — |
| **Nostalgic Axe** | `×1.5` | 💥 `3×3×3` Cube Blast | `1 / 25` |
| **Nilaxe** | `×2.5` | ⚡ 8-Way Energy Rays (5 blocks) | `1 / 20` |

- 🛡️ **Protected Ores** — Rare ores (`Exotic+` tier, e.g. *Ultranium*) are protected from accidental AoE destruction: blasts reveal them intact with a dedicated sound and chat coordinates.
- 📦 **Persistent Virtual Ore Inventory** — Per-player `long` counters (no 64-stack limit) saved in server NBT and synced to the client over Fabric Networking (singleplayer & multiplayer ready).
- 📊 **In-Game Mining HUD** — Displays live **Depth (`m`)**, **Total Blocks Mined**, and collected ores sorted by rarity. Press **`H`** to toggle visibility.
- 🧭 **Dedicated Creative Tab** — Find all pickaxes, blocks, and the **Lunar Teleporter** under the **Gregvregs RNG** Creative tab.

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
3. Launch Minecraft with your **Fabric 1.20.1** profile.

### How to Play / Test
1. **Create a new world** (recommended so `Luna Refuge` generates with `unrevealed_rock`).
2. In **Creative mode**, open the **Gregvregs RNG** tab and grab the **Lunar Teleporter** along with the pickaxes.
   - *In Survival, craft the Lunar Teleporter with 9 Diamond Pickaxes in a 3×3 grid.*
3. **Right-click** the **Lunar Teleporter** to travel to **Luna Refuge** (right-click again to return safely to the Overworld spawn).
4. Switch to Survival (`/gamemode survival`) and start mining the `Moon Stone` surface! Press **`H`** anytime to toggle the HUD.

---

## 🛠️ Building from Source

```bash
git clone https://github.com/gregvreg/gregvregs-rng-1.20.1.git
cd gregvregs-rng-1.20.1
./gradlew build
```

The playable mod JAR will be output to `build/libs/gregvregs-rng-<version>.jar`.

---

## 🗺️ Roadmap

- [x] Persistent **On-Exposure** mining (`unrevealed_rock`), batch AoE pickaxes, Protected Ores, virtual ore inventory & HUD sync
- [ ] **Layers & Depth System** — Multi-layer worlds with transition zones and **⚡ Ionized / 🌌 Spectral** ore variants
- [ ] **Dynamic Caves** — Normal, Special & **Gilded Caves** with `Cave Ore Luck` and `Cave Type Luck`
- [ ] **Dedicated GUI** — Ore Encyclopedia, list-based Pickaxe/Gear Crafting (no 3×3 grid), and **Pin Recipe** HUD tracker
- [ ] **Mine Reset, Server Topbar Events & Gears** — Mine capacity reset, global timed events, bombs, coils, and ore radars

---

## 📄 License

This project is licensed under the terms of the [LICENSE](LICENSE) file.
