# Enhanced Original Items

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-green.svg)   ![Fabric](https://img.shields.io/badge/Loader-Fabric-blue.svg)

本项目根据MIT许可证授权。

增强原版物品，不新增任何物品，只给 Minecraft 原版已有的物品加上更实用的被动效果和交互方式。

## 简介

* [中文](README_zh.md) *(当前页面)*
* [English](README.md)

## 功能

#### 末影之眼 · 探测与夜视

手持末影之眼（主手或副手）时：

* 周围 100 格内的生物获得**发光**效果，便于定位
* 自身获得**夜视**效果

#### 烈焰物品 · 手持点燃

手持以下物品时自身会着火 2 秒：

* 烈焰棒
* 烈焰粉
* 岩浆块

*主手、副手均生效。*

#### 下界合金全套 · 抗火

穿戴完整的下界合金盔甲（头盔、胸甲、护腿、靴子）时，获得**抗火**效果。

#### 潜行投掷 · 箭矢与火焰弹

潜行状态下，手持以下物品右键可直接投掷：

* 火焰弹 → 发射火球
* 箭 → 发射箭矢
* 光灵箭 → 发射光灵箭
* 药箭 → 发射带药水效果的箭

*非潜行状态保持原版行为，不影响正常使用。*

### 依赖

本模组基于 Fabric，需要以下前置模组：


| 依赖                                                                                                                | 说明                         |
| :------------------------------------------------------------------------------------------------------------------ | :--------------------------- |
| <a href="https://modrinth.com/mod/fabric-api" target="_blank" rel="nofollow">Fabric API</a>                         | 必需                         |
| <a href="https://modrinth.com/mod/fabric-language-kotlin" target="_blank" rel="nofollow">Fabric Language Kotlin</a> | 必需（模组使用 Kotlin 编写） |

### 安装

1. 安装对应 Minecraft 版本的 [Fabric Loader](https://fabricmc.net/use/)
2. 将 Fabric API、Fabric Language Kotlin 和本模组放入 `mods` 文件夹
   * **GitHub**: 点击 [releases](https://github.com/Jade-Cyan/Enhanced_original_items/releases) 下载 `enhanced_original_items-x.x.x.jar` 文件（注意不要下载 `-sources.jar` 源码文件）。
   * **CurseForge**: 在 [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-original-items) 下载。
3. 启动游戏

### 支持版本

* Minecraft 1.20.1
* Fabric Loader

### 说明

本模组不添加新物品、不修改配方，仅通过事件监听增强原版物品行为，与大多数模组兼容。

---

### 🛠️ 开发者说明

如果你想要参与代码贡献、自行编译模组或了解底层实现，请参考：
👉 **[点击此处跳转到开发说明 (DEVELOPMENT_zh.md)](DEVELOPMENT_zh.md)**
