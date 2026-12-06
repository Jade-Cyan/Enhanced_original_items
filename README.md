# Enhanced Original Items

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green.svg)   ![Fabric](https://img.shields.io/badge/Loader-Fabric-blue.svg)

This project is licensed under the MIT License.

Enhances vanilla items without adding any new items—only gives existing Minecraft vanilla items more practical passive effects and interaction methods.

## Introduction

* [中文](README_zh.md)
* [English](README.md) *(Current page)*

## Features

#### Eye of Ender · Detection & Night Vision

While holding an Eye of Ender (main hand or off hand):

* Mobs within 100 blocks gain the **Glowing** effect, making them easier to locate
* You gain the **Night Vision** effect

#### Blaze Items · Ignite While Holding

Holding the following items sets you on fire for 2 seconds:

* Blaze Rod
* Blaze Powder
* Magma Block

*Works in both main hand and off hand.*

#### Full Netherite Set · Fire Resistance

Wearing a complete set of Netherite armor (helmet, chestplate, leggings, boots) grants the **Fire Resistance** effect.

#### Sneak Throw · Arrows & Fire Charges

While sneaking, right-clicking with the following items in hand throws them directly:

* Fire Charge → launches a fireball
* Arrow → fires an arrow
* Spectral Arrow → fires a spectral arrow
* Tipped Arrow → fires an arrow with the potion effect

*Non-sneaking behavior remains vanilla and does not affect normal use.*

### Dependencies

This mod is based on Fabric and requires the following mods:


| Dependency                                                                                                          | Description                             |
| :------------------------------------------------------------------------------------------------------------------ | :-------------------------------------- |
| <a href="https://modrinth.com/mod/fabric-api" target="_blank" rel="nofollow">Fabric API</a>                         | Required                                |
| <a href="https://modrinth.com/mod/fabric-language-kotlin" target="_blank" rel="nofollow">Fabric Language Kotlin</a> | Required (the mod is written in Kotlin) |

### Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for the corresponding Minecraft version.
2. Place Fabric API, Fabric Language Kotlin, and this mod into the `mods` folder.
   * **GitHub**: Click [releases](https://github.com/Jade-Cyan/Enhanced_original_items/releases) and download the `enhanced_original_items-x.x.x.jar` file (do not download the `-sources.jar` file).
   * **CurseForge**: Download from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-original-items).
3. Launch the game.

### Supported Versions

* Minecraft 1.20.1
* Fabric Loader

### Notes

This mod does not add new items or modify recipes. It only enhances vanilla item behavior through event listeners and is compatible with most mods.

---

### 🛠️ Development

If you want to contribute to the code, compile the mod yourself, or learn about the underlying implementation, please refer to:
👉 **[Click here to view the development guide (DEVELOPMENT.md)](DEVELOPMENT.md)**
