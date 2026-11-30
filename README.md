# Gregvregs RNG (Minecraft 1.20.1 • Fabric)

Mod Minecraft **Fabric 1.20.1** inspiré du jeu **REx: Reincarnated** (Roblox) : minage sandbox infini basé sur la RNG, génération dynamique à la volée (*On-Exposure*), pioches à capacités AoE, minerais protégés et inventaire virtuel persistant.

---

## Fonctionnalités actuelles (`v1.0.0`)

- **Dimension `Luna Refuge`** : monde de minage dédié avec structure de spawn générée une seule fois par sauvegarde (`PersistentState`) et sous-sol rempli de `Unrevealed Rock`.
- **Génération *On-Exposure*** : casser un bloc révèle instantanément ses 6 voisins selon ta **Layer Luck**, avec un tirage RNG indépendant de l'ordre de déclaration.
- **Pioches & Capacités AoE** (incassables, avec tooltips de stats) :
  - **Default Pickaxe** — Layer Luck `x1.0`
  - **Nostalgic Axe** — Layer Luck `x1.5` • *3×3×3 Cube Blast* (`1/25`)
  - **Nilaxe** — Layer Luck `x2.5` • *8-Way Energy Rays* (`1/20`)
- **Protected Ores** : les minerais de tier `Exotic+` (ex. *Ultranium*) ne peuvent jamais être détruits accidentellement par une explosion AoE ; ils sont révélés avec un son dédié et leurs coordonnées dans le chat.
- **Inventaire virtuel persistant & HUD** :
  - Compteurs `long` par joueur sauvegardés en NBT sur le serveur (compatible solo et multijoueur) et synchronisés au client par paquet réseau.
  - HUD en jeu affichant la **profondeur** (`Depth`), le **nombre de blocs minés** et tes minerais récoltés (touche **`H`** pour afficher/masquer).
- **Onglet Créatif dédié** : *Gregvregs RNG* regroupant toutes les pioches, blocs et le *Lunar Teleporter*.

---

## Comment installer et essayer le mod

### Prérequis
1. **Minecraft 1.20.1**
2. **Fabric Loader** pour Minecraft 1.20.1 (`>= 0.14.21`, recommandé : dernière version sur [fabricmc.net](https://fabricmc.net/use/installer/))
3. **Fabric API** pour Minecraft 1.20.1 (téléchargeable sur [Modrinth](https://modrinth.com/mod/fabric-api/versions?g=1.20.1) ou CurseForge)

### Installation
1. Va dans l'onglet [**Releases**](https://github.com/gregvreg/gregvregs-rng-1.20.1/releases) du dépôt et télécharge le fichier `gregvregs-rng-<version>.jar` *(ne prends pas le fichier `-sources.jar`)*.
2. Place `gregvregs-rng-<version>.jar` et `fabric-api-...jar` dans ton dossier `mods` :
   - **Windows** : `%appdata%\.minecraft\mods` (ou le dossier `mods` de ton instance Prism Launcher / Modrinth App / CurseForge)
   - **macOS** : `~/Library/Application Support/minecraft/mods`
   - **Linux** : `~/.minecraft/mods`
3. Lance Minecraft avec le profil **Fabric 1.20.1**.

### Tester en jeu
1. **Crée un nouveau monde** (recommandé pour profiter de la nouvelle génération `unrevealed_rock` de Luna Refuge).
2. En mode **Créatif**, ouvre l'onglet **Gregvregs RNG** et récupère le **Lunar Teleporter** et les pioches (*Default Pickaxe*, *Nostalgic Axe*, *Nilaxe*).
   - *(En Survie, le Lunar Teleporter se crafte avec 9 pioches en diamant en grille 3×3.)*
3. Fais **clic droit** avec le **Lunar Teleporter** pour aller dans **Luna Refuge** (clic droit à nouveau pour revenir au spawn de l'Overworld).
4. Passe en Survie (`/gamemode survival`) et mine la couche de surface (`Moon Stone`) : les blocs sous-jacents se révèlent dynamiquement au fil du minage et tes compteurs s'affichent en haut à gauche (**`H`** pour toggle le HUD).

---

## Compiler depuis les sources

```bash
./gradlew build
```

Le `.jar` prêt à installer dans `mods/` est généré dans `build/libs/gregvregs-rng-<version>.jar`.

---

## Roadmap

- [x] Génération *On-Exposure* persistante (`unrevealed_rock`), pioches AoE, Protected Ores, inventaire virtuel + sync réseau
- [ ] Couches (*Layers*) avec transitions, profondeur virtuelle & variantes **Ionized / Spectral**
- [ ] Système de **Caves** (normales, spéciales, *Gilded Cave*) avec `Cave Ore Luck` et `Cave Type Luck`
- [ ] GUI dédié (Inventaire d'Ores, Craft sans grille 3×3, *Pin Recipe*)
- [ ] **Mine Reset**, **Topbar Events** serveur et **Gears** (bombes, coils, radars)
